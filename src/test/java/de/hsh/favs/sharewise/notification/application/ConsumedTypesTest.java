package de.hsh.favs.sharewise.notification.application;

import static org.assertj.core.api.Assertions.assertThat;

import de.hsh.favs.sharewise.messaging.MessageHandler;
import de.hsh.favs.sharewise.messaging.MessagingProperties;
import de.hsh.favs.sharewise.notification.ServiceIntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * A type in {@code sharewise.messaging.consumes} without a handler would fill the
 * dead-letter queue, a handler whose type is missing there would never be called.
 */
@ServiceIntegrationTest
class ConsumedTypesTest {

	@Autowired
	List<MessageHandler> handlers;

	@Autowired
	MessagingProperties messaging;

	@Test
	void everyConsumedTypeHasOneHandlerAndTheOtherWayRound() {
		assertThat(handlers).extracting(MessageHandler::type)
			.containsExactlyInAnyOrderElementsOf(messaging.consumes())
			.hasSize(17);
	}

}
