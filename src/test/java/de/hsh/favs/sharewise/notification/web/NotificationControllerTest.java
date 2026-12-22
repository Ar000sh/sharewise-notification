package de.hsh.favs.sharewise.notification.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.hsh.favs.sharewise.notification.MutableClock;
import de.hsh.favs.sharewise.notification.ServiceIntegrationTest;
import de.hsh.favs.sharewise.notification.TestTokens;
import de.hsh.favs.sharewise.notification.application.NotificationService;
import de.hsh.favs.sharewise.notification.domain.GroupId;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * API contract of the inbox. The entries are written through the service; how a message
 * becomes an entry is tested with the handlers.
 */
@ServiceIntegrationTest
class NotificationControllerTest {

	static final Instant NOW = MutableClock.START;

	@Autowired
	MockMvc mvc;

	@Autowired
	JsonMapper json;

	@Autowired
	NotificationService notifications;

	UserId alice = new UserId(UUID.randomUUID());

	UserId bob = new UserId(UUID.randomUUID());

	GroupId group = new GroupId(UUID.randomUUID());

	@Test
	void anEntryHasExactlyTheFieldsOfTheContract() throws Exception {
		// given
		UUID reference = UUID.randomUUID();
		notifications.record(Notification.notify(alice, NotificationType.MEMBER_JOINED, group, "Mallorca 2027", bob,
				reference, NOW));

		// when
		JsonNode entry = items(alice, "").get(0);

		// then
		assertThat(entry.propertyNames()).containsExactlyInAnyOrder("id", "type", "occurredAt", "readAt", "actorId",
				"group", "reference", "expenseTitle", "change", "reason");
		assertThat(entry.get("type").asString()).isEqualTo("MEMBER_JOINED");
		assertThat(entry.get("occurredAt").asString()).isEqualTo("2027-06-01T10:00:00Z");
		assertThat(entry.get("readAt").isNull()).isTrue();
		assertThat(entry.get("actorId").asString()).isEqualTo(bob.value().toString());
		assertThat(entry.get("group").propertyNames()).containsExactlyInAnyOrder("id", "name");
		assertThat(entry.get("group").get("id").asString()).isEqualTo(group.value().toString());
		assertThat(entry.get("group").get("name").asString()).isEqualTo("Mallorca 2027");
		assertThat(entry.get("reference").asString()).isEqualTo(reference.toString());
		assertThat(entry.get("reason").isNull()).isTrue();
	}

	@Test
	void anEntryAboutWhatWasNotDoneSaysWhatAndWhyAndNamesNobody() throws Exception {
		// given
		notifications.record(Notification.notDone(alice, NotificationType.EXPENSE_REJECTED, group, "Mallorca 2027",
				"Dinner", "RECORD", "GROUP_NOT_OPEN", UUID.randomUUID(), NOW));

		// when
		JsonNode entry = items(alice, "").get(0);

		// then
		assertThat(entry.get("actorId").isNull()).isTrue();
		assertThat(entry.get("expenseTitle").asString()).isEqualTo("Dinner");
		assertThat(entry.get("change").asString()).isEqualTo("RECORD");
		assertThat(entry.get("reason").asString()).isEqualTo("GROUP_NOT_OPEN");
	}

	@Test
	void newestFirst() throws Exception {
		// given
		joined(alice, NOW.plusSeconds(1));
		joined(alice, NOW.plusSeconds(3));
		joined(alice, NOW.plusSeconds(2));

		// when / then
		inbox(alice, "").andExpect(jsonPath("$.items[0].occurredAt").value("2027-06-01T10:00:03Z"))
			.andExpect(jsonPath("$.items[1].occurredAt").value("2027-06-01T10:00:02Z"))
			.andExpect(jsonPath("$.items[2].occurredAt").value("2027-06-01T10:00:01Z"));
	}

	@Test
	void readingOneLowersTheCountAndTheUnreadFilterListsOnlyTheOthers() throws Exception {
		// given
		joined(alice, NOW);
		joined(alice, NOW.plusSeconds(1));
		String newest = items(alice, "").get(0).get("id").asString();
		String older = items(alice, "").get(1).get("id").asString();

		// when
		markRead(alice, newest).andExpect(status().isNoContent());

		// then
		inbox(alice, "?unread=true").andExpect(jsonPath("$.unreadCount").value(1))
			.andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.items[0].id").value(older));
		inbox(alice, "").andExpect(jsonPath("$.items.length()").value(2))
			.andExpect(jsonPath("$.items[0].readAt").value("2027-06-01T10:00:00Z"));
	}

	@Test
	void readAllMarksOnlyTheCallersEntries() throws Exception {
		// given
		joined(alice, NOW);
		joined(alice, NOW.plusSeconds(1));
		joined(bob, NOW);

		// when
		mvc.perform(post("/notifications/read-all").header("Authorization", TestTokens.bearer(alice)))
			.andExpect(status().isNoContent());

		// then
		inbox(alice, "").andExpect(jsonPath("$.unreadCount").value(0));
		inbox(bob, "").andExpect(jsonPath("$.unreadCount").value(1));
	}

	@Test
	void anotherPersonsEntryIs404NotificationNotFoundAndStaysUnread() throws Exception {
		// given
		joined(alice, NOW);
		String id = items(alice, "").get(0).get("id").asString();

		// when / then
		markRead(bob, id).andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith("application/problem+json"))
			.andExpect(jsonPath("$.code").value("NOTIFICATION_NOT_FOUND"));
		markRead(bob, UUID.randomUUID().toString()).andExpect(status().isNotFound());
		inbox(alice, "").andExpect(jsonPath("$.unreadCount").value(1));
	}

	@Test
	void theLimitCapsTheListButNotTheUnreadCount() throws Exception {
		// given
		joined(alice, NOW);
		joined(alice, NOW.plusSeconds(1));

		// when / then
		inbox(alice, "?limit=1").andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.unreadCount").value(2));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "51", "-1", "abc" })
	void aLimitOutsideOneToFiftyIs400(String limit) throws Exception {
		inbox(alice, "?limit=" + limit).andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith("application/problem+json"))
			.andExpect(jsonPath("$.code").value("BAD_REQUEST"));
	}

	@Test
	void aMalformedIdIs400() throws Exception {
		markRead(alice, "not-a-uuid").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("BAD_REQUEST"));
	}

	@Test
	void everyEndpointWithoutATokenIs401() throws Exception {
		mvc.perform(get("/notifications")).andExpect(status().isUnauthorized());
		mvc.perform(post("/notifications/read-all")).andExpect(status().isUnauthorized());
		mvc.perform(post("/notifications/" + UUID.randomUUID() + "/read")).andExpect(status().isUnauthorized());
	}

	private void joined(UserId recipient, Instant occurredAt) {
		notifications.record(Notification.notify(recipient, NotificationType.MEMBER_JOINED, group, "Mallorca 2027",
				new UserId(UUID.randomUUID()), UUID.randomUUID(), occurredAt));
	}

	private ResultActions inbox(UserId caller, String query) throws Exception {
		return mvc.perform(get("/notifications" + query).header("Authorization", TestTokens.bearer(caller)));
	}

	private JsonNode items(UserId caller, String query) throws Exception {
		return json.readTree(inbox(caller, query).andReturn().getResponse().getContentAsString()).get("items");
	}

	private ResultActions markRead(UserId caller, String id) throws Exception {
		return mvc.perform(post("/notifications/" + id + "/read").header("Authorization", TestTokens.bearer(caller)));
	}

}
