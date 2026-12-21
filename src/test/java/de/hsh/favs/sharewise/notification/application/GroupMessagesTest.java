package de.hsh.favs.sharewise.notification.application;

import static org.assertj.core.api.Assertions.assertThat;

import de.hsh.favs.sharewise.notification.Messages;
import de.hsh.favs.sharewise.notification.ServiceIntegrationTest;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Who hears what about a group, from the message as group sends it to the stored entry.
 */
@ServiceIntegrationTest
class GroupMessagesTest {

	@Autowired
	RabbitTemplate rabbit;

	@Autowired
	JdbcTemplate jdbc;

	Messages messages;

	UUID group = UUID.randomUUID();

	UUID alice = UUID.randomUUID();

	UUID bob = UUID.randomUUID();

	UUID carol = UUID.randomUUID();

	@BeforeEach
	void setUp() {
		messages = new Messages(rabbit, jdbc);
	}

	@Test
	void aJoinTellsTheInviter() {
		// when
		messages.deliver("group.member-joined", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "role": "MEMBER", "invitedBy": "%s"}"""
			.formatted(group, bob, alice));

		// then
		hasOneEntry(alice, "MEMBER_JOINED", bob, bob);
		assertThat(messages.entriesOf(bob)).isEmpty();
	}

	@Test
	void theEntryKeepsTheTimeOfTheMessage() {
		// when
		messages.deliver("group.member-joined", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "role": "MEMBER", "invitedBy": "%s"}"""
			.formatted(group, bob, alice));

		// then
		assertThat(messages.entriesOf(alice).get(0)).containsEntry("occurred_at",
				Timestamp.from(Instant.parse(Messages.OCCURRED_AT)));
	}

	@Test
	void theCreatorsOwnJoinTellsNobody() {
		// when
		messages.deliver("group.member-joined", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "role": "ADMIN", "invitedBy": null}"""
			.formatted(group, alice));

		// then
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void leavingTellsThePersonWhoLeft() {
		// when
		messages.deliver("group.member-left", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s"}""".formatted(group, bob));

		// then
		hasOneEntry(bob, "MEMBER_LEFT", null, bob);
	}

	@Test
	void aRemovalTellsTheRemovedPerson() {
		// when
		messages.deliver("group.member-removed", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "removedBy": "%s"}""".formatted(group,
				bob, alice));

		// then
		hasOneEntry(bob, "MEMBER_REMOVED", alice, bob);
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void aPromotionTellsThePromotedPerson() {
		// when
		messages.deliver("group.member-promoted", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "promotedBy": "%s"}""".formatted(group,
				bob, alice));

		// then
		hasOneEntry(bob, "MEMBER_PROMOTED", alice, bob);
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void aDeclineTellsTheInviterAndPointsAtTheInvitation() {
		// given
		UUID invitation = UUID.randomUUID();

		// when
		messages.deliver("group.invitation-declined",
				"""
						{"groupId": "%s", "groupName": "Mallorca 2027", "invitationId": "%s", "invitee": "%s", "invitedBy": "%s"}"""
					.formatted(group, invitation, bob, alice));

		// then
		hasOneEntry(alice, "INVITATION_DECLINED", bob, invitation);
	}

	@Test
	void closingTellsEveryActiveMemberButTheAdmin() {
		// when
		messages.deliver("group.closed-for-settlement",
				"""
						{"groupId": "%s", "groupName": "Mallorca 2027", "closedBy": "%s", "activeMembers": ["%s", "%s", "%s"]}"""
					.formatted(group, alice, alice, bob, carol));

		// then
		hasOneEntry(bob, "GROUP_CLOSED", alice, group);
		hasOneEntry(carol, "GROUP_CLOSED", alice, group);
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void reopeningTellsEveryActiveMemberButTheAdmin() {
		// when
		messages.deliver("group.reopened",
				"""
						{"groupId": "%s", "groupName": "Mallorca 2027", "reopenedBy": "%s", "activeMembers": ["%s", "%s", "%s"]}"""
					.formatted(group, alice, alice, bob, carol));

		// then
		hasOneEntry(bob, "GROUP_REOPENED", alice, group);
		hasOneEntry(carol, "GROUP_REOPENED", alice, group);
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void archivingTellsEveryActiveMemberButTheAdmin() {
		// when
		messages.deliver("group.archived",
				"""
						{"groupId": "%s", "groupName": "Mallorca 2027", "archivedBy": "%s", "activeMembers": ["%s", "%s", "%s"]}"""
					.formatted(group, alice, alice, bob, carol));

		// then
		hasOneEntry(bob, "GROUP_ARCHIVED", alice, group);
		hasOneEntry(carol, "GROUP_ARCHIVED", alice, group);
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void anArchiveNobodyDidTellsEverybodyWithoutAnActor() {
		// when
		messages.deliver("group.archived", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "archivedBy": null, "activeMembers": ["%s", "%s"]}"""
			.formatted(group, alice, bob));

		// then
		hasOneEntry(alice, "GROUP_ARCHIVED", null, group);
		hasOneEntry(bob, "GROUP_ARCHIVED", null, group);
	}

	@Test
	void theSameMessageTwiceCreatesOneEntry() {
		// given
		String join = """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "role": "MEMBER", "invitedBy": "%s"}"""
			.formatted(group, bob, alice);
		UUID id = messages.deliver("group.member-joined", join);

		// when it comes again (and a later message has been processed)
		messages.send(id, "group.member-joined", join);
		messages.deliver("group.member-left", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s"}""".formatted(group, carol));

		// then
		hasOneEntry(alice, "MEMBER_JOINED", bob, bob);
	}

	@Test
	void theSameContentUnderTwoIdsCreatesTwoEntries() {
		// given
		String join = """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "role": "MEMBER", "invitedBy": "%s"}"""
			.formatted(group, bob, alice);

		// when
		messages.deliver("group.member-joined", join);
		messages.deliver("group.member-joined", join);

		// then
		assertThat(messages.entriesOf(alice)).hasSize(2);
	}

	@Test
	void anUnknownFieldIsIgnored() {
		// when
		messages.deliver("group.member-left", """
				{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "addedLater": {"a": [1]}}"""
			.formatted(group, bob));

		// then
		hasOneEntry(bob, "MEMBER_LEFT", null, bob);
	}

	private void hasOneEntry(UUID recipient, String type, UUID actor, UUID reference) {
		assertThat(messages.entriesOf(recipient)).singleElement()
			.satisfies(entry -> assertThat(entry).containsEntry("type", type)
				.containsEntry("actor_id", actor)
				.containsEntry("reference", reference)
				.containsEntry("group_id", group)
				.containsEntry("group_name", "Mallorca 2027")
				.containsEntry("read_at", null));
	}

}
