package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.messaging.IncomingMessage;
import de.hsh.favs.sharewise.messaging.MessageHandler;
import de.hsh.favs.sharewise.notification.domain.GroupId;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Tells the person who reported a payment or waived a debt that it was not recorded.
 * Nobody sends this message before settlement is a service.
 */
@Component
class SettlementPaymentNotRecordedHandler implements MessageHandler {

	private final NotificationService notifications;

	SettlementPaymentNotRecordedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "settlement.payment-not-recorded";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notDone(new UserId(body.actor()), NotificationType.PAYMENT_NOT_RECORDED,
				new GroupId(body.groupId()), body.groupName(), null, body.change(), body.reason(), body.paymentId(),
				message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID paymentId, UUID groupId, String groupName, String change, UUID actor, String reason) {

	}

}
