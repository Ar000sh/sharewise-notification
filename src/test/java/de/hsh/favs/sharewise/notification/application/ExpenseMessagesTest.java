package de.hsh.favs.sharewise.notification.application;

import static org.assertj.core.api.Assertions.assertThat;

import de.hsh.favs.sharewise.notification.Messages;
import de.hsh.favs.sharewise.notification.ServiceIntegrationTest;
import java.util.Arrays;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Who hears about an expense, from the message as expense sends it to the stored entry.
 */
@ServiceIntegrationTest
class ExpenseMessagesTest {

	@Autowired
	RabbitTemplate rabbit;

	@Autowired
	JdbcTemplate jdbc;

	Messages messages;

	UUID group = UUID.randomUUID();

	UUID alice = UUID.randomUUID();

	UUID bob = UUID.randomUUID();

	UUID carol = UUID.randomUUID();

	UUID david = UUID.randomUUID();

	UUID expense = UUID.randomUUID();

	@BeforeEach
	void setUp() {
		messages = new Messages(rabbit, jdbc);
	}

	@Test
	void aRecordedExpenseTellsEverybodyButTheRecorder() {
		// when
		messages.deliver("expense.recorded", """
				{"expenseId": "%s", "groupId": "%s", "groupName": "Mallorca 2027", "paidBy": "%s", "recordedBy": "%s",
				 "totalAmount": {"amount": "40.00", "currency": "EUR"}, "shares": %s}""".formatted(expense, group,
				alice, alice, shares(alice, bob, carol)));

		// then
		hasOneEntry(bob, "EXPENSE_RECORDED", alice, expense);
		hasOneEntry(carol, "EXPENSE_RECORDED", alice, expense);
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void aPayerWhoDoesNotShareIsTold() {
		// when
		messages.deliver("expense.recorded", """
				{"expenseId": "%s", "groupId": "%s", "groupName": "Mallorca 2027", "paidBy": "%s", "recordedBy": "%s",
				 "totalAmount": {"amount": "40.00", "currency": "EUR"}, "shares": %s}""".formatted(expense, group, bob,
				carol, shares(carol, david)));

		// then
		hasOneEntry(bob, "EXPENSE_RECORDED", carol, expense);
		hasOneEntry(david, "EXPENSE_RECORDED", carol, expense);
		assertThat(messages.entriesOf(carol)).isEmpty();
	}

	@Test
	void aCorrectionTellsTheOldAndTheNewPeople() {
		// when Alice makes Carol the payer instead of Bob and drops David
		messages.deliver("expense.corrected",
				"""
						{"expenseId": "%s", "groupId": "%s", "groupName": "Mallorca 2027", "revisionId": "%s", "correctedBy": "%s",
						 "previousPaidBy": "%s", "previousTotalAmount": {"amount": "40.00", "currency": "EUR"}, "previousShares": %s,
						 "paidBy": "%s", "totalAmount": {"amount": "50.00", "currency": "EUR"}, "shares": %s}"""
					.formatted(expense, group, UUID.randomUUID(), alice, bob, shares(alice, david), carol,
							shares(alice)));

		// then
		hasOneEntry(bob, "EXPENSE_CORRECTED", alice, expense);
		hasOneEntry(carol, "EXPENSE_CORRECTED", alice, expense);
		hasOneEntry(david, "EXPENSE_CORRECTED", alice, expense);
		assertThat(messages.entriesOf(alice)).isEmpty();
	}

	@Test
	void aRemovalTellsEverybodyButTheRemover() {
		// when
		messages.deliver("expense.removed",
				"""
						{"expenseId": "%s", "groupId": "%s", "groupName": "Mallorca 2027", "removalId": "%s", "removedBy": "%s", "paidBy": "%s",
						 "totalAmount": {"amount": "40.00", "currency": "EUR"}, "shares": %s}"""
					.formatted(expense, group, UUID.randomUUID(), bob, alice, shares(alice, bob, carol)));

		// then
		hasOneEntry(alice, "EXPENSE_REMOVED", bob, expense);
		hasOneEntry(carol, "EXPENSE_REMOVED", bob, expense);
		assertThat(messages.entriesOf(bob)).isEmpty();
	}

	private static String shares(UUID... participants) {
		return Arrays.stream(participants)
			.map(participant -> """
					{"participantId": "%s", "owedShare": {"amount": "10.00", "currency": "EUR"}}"""
				.formatted(participant))
			.collect(Collectors.joining(", ", "[", "]"));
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
