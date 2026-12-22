package de.hsh.favs.sharewise.notification.application;

import static org.assertj.core.api.Assertions.assertThat;

import de.hsh.favs.sharewise.notification.Messages;
import de.hsh.favs.sharewise.notification.ServiceIntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * What people hear about their own action that did not go through. No service sends these
 * messages yet, so these tests are the only proof until expense, settlement and group are
 * services.
 */
@ServiceIntegrationTest
class RefusalMessagesTest {

	@Autowired
	RabbitTemplate rabbit;

	@Autowired
	JdbcTemplate jdbc;

	Messages messages;

	UUID group = UUID.randomUUID();

	UUID alice = UUID.randomUUID();

	UUID bob = UUID.randomUUID();

	@BeforeEach
	void setUp() {
		messages = new Messages(rabbit, jdbc);
	}

	@ParameterizedTest
	@ValueSource(strings = { "GROUP_NOT_OPEN", "CHECK_TIMED_OUT", "SOMETHING_NEW" })
	void aRejectedExpenseTellsTheActorWithTitleChangeAndReason(String reason) {
		// given
		UUID expense = UUID.randomUUID();

		// when
		messages.deliver("expense.rejected",
				"""
						{"expenseId": "%s", "groupId": "%s", "groupName": "Mallorca 2027", "title": "Dinner", "bookingReference": "%s",
						 "change": "RECORD", "actor": "%s", "reason": "%s"}"""
					.formatted(expense, group, UUID.randomUUID(), bob, reason));

		// then
		hasOneEntry(bob, "EXPENSE_REJECTED", expense, "Dinner", "RECORD", reason);
	}

	@Test
	void anUnrecordedPaymentTellsTheActor() {
		// given
		UUID payment = UUID.randomUUID();

		// when
		messages.deliver("settlement.payment-not-recorded",
				"""
						{"paymentId": "%s", "groupId": "%s", "groupName": "Mallorca 2027", "change": "WAIVER", "actor": "%s", "reason": "CHECK_TIMED_OUT"}"""
					.formatted(payment, group, alice));

		// then
		hasOneEntry(alice, "PAYMENT_NOT_RECORDED", payment, null, "WAIVER", "CHECK_TIMED_OUT");
	}

	@Test
	void aRefusedMembershipChangeTellsWhoAsked() {
		// when
		messages.deliver("group.membership-change-refused",
				"""
						{"groupId": "%s", "groupName": "Mallorca 2027", "userId": "%s", "change": "LEAVE", "reason": "BALANCE_NOT_ZERO"}"""
					.formatted(group, bob));

		// then
		hasOneEntry(bob, "MEMBERSHIP_CHANGE_REFUSED", group, null, "LEAVE", "BALANCE_NOT_ZERO");
	}

	private void hasOneEntry(UUID recipient, String type, UUID reference, String title, String change, String reason) {
		assertThat(messages.entriesOf(recipient)).singleElement()
			.satisfies(entry -> assertThat(entry).containsEntry("type", type)
				.containsEntry("actor_id", null)
				.containsEntry("reference", reference)
				.containsEntry("group_id", group)
				.containsEntry("group_name", "Mallorca 2027")
				.containsEntry("expense_title", title)
				.containsEntry("change", change)
				.containsEntry("reason", reason));
	}

}
