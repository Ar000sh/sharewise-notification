package de.hsh.favs.sharewise.notification.application;

import static org.assertj.core.api.Assertions.assertThat;

import de.hsh.favs.sharewise.notification.Messages;
import de.hsh.favs.sharewise.notification.ServiceIntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * What the debtor hears about a payment, from the message as settlement sends it to the
 * stored entry.
 */
@ServiceIntegrationTest
class SettlementMessagesTest {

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
	@CsvSource({ "settlement.payment-confirmed, PAYMENT_CONFIRMED", "settlement.payment-rejected, PAYMENT_REJECTED",
			"settlement.debt-waived, DEBT_WAIVED" })
	void theCreditorsAnswerTellsTheDebtor(String messageType, String entryType) {
		// given
		UUID payment = UUID.randomUUID();

		// when
		messages.deliver(messageType,
				"""
						{"paymentId": "%s", "groupId": "%s", "groupName": "Mallorca 2027", "fromDebtor": "%s", "toCreditor": "%s",
						 "amount": {"amount": "50.00", "currency": "EUR"}}"""
					.formatted(payment, group, bob, alice));

		// then
		hasOneEntry(bob, entryType, alice, payment);
		assertThat(messages.entriesOf(alice)).isEmpty();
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
