package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.messaging.IncomingMessage;
import de.hsh.favs.sharewise.messaging.MessageHandler;
import de.hsh.favs.sharewise.notification.domain.GroupId;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Tells the debtor that the creditor confirmed the payment (R16). */
@Component
class SettlementPaymentConfirmedHandler implements MessageHandler {

	private final NotificationService notifications;

	SettlementPaymentConfirmedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "settlement.payment-confirmed";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notify(new UserId(body.fromDebtor()), NotificationType.PAYMENT_CONFIRMED,
				new GroupId(body.groupId()), body.groupName(), new UserId(body.toCreditor()), body.paymentId(),
				message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID paymentId, UUID groupId, String groupName, UUID fromDebtor, UUID toCreditor) {

	}

}
