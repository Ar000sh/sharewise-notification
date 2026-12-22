package de.hsh.favs.sharewise.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Sends messages to the service the way another service does: through RabbitMQ, with the
 * body as JSON text exactly as messages.md of the sharewise repository describes it.
 */
public class Messages {

	/** Not the time of the test clock, so an entry stamped with the clock is noticed. */
	public static final String OCCURRED_AT = "2027-05-31T08:15:00Z";

	private final RabbitTemplate rabbit;

	private final JdbcTemplate jdbc;

	public Messages(RabbitTemplate rabbit, JdbcTemplate jdbc) {
		this.rabbit = rabbit;
		this.jdbc = jdbc;
	}

	/** Sends a new message and waits until the service has processed it. */
	public UUID deliver(String type, String json) {
		UUID id = UUID.randomUUID();
		send(id, type, json);
		await().atMost(Duration.ofSeconds(15))
			.untilAsserted(
					() -> assertThat(jdbc.queryForObject("SELECT count(*) FROM processed_messages WHERE message_id = ?",
							Integer.class, id))
						.isEqualTo(1));
		return id;
	}

	/** Sends without waiting, also for an id that was sent before. */
	public void send(UUID id, String type, String json) {
		rabbit.send("sharewise.events", type,
				MessageBuilder.withBody(json.getBytes(StandardCharsets.UTF_8))
					.setContentType(MessageProperties.CONTENT_TYPE_JSON)
					.setHeader("message-id", id.toString())
					.setHeader("message-type", type)
					.setHeader("message-version", 1)
					.setHeader("occurred-at", OCCURRED_AT)
					.build());
	}

	/** The person's entries as they are stored. */
	public List<Map<String, Object>> entriesOf(UUID recipient) {
		return jdbc.queryForList("SELECT * FROM notifications WHERE recipient_id = ?", recipient);
	}

}
