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
 * Tells the person who left that they are out (J10): leaving is answered later than the
 * click once group is a service, so the entry is the confirmation.
 */
@Component
class MemberLeftHandler implements MessageHandler {

	private final NotificationService notifications;

	MemberLeftHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.member-left";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notify(new UserId(body.userId()), NotificationType.MEMBER_LEFT,
				new GroupId(body.groupId()), body.groupName(), null, body.userId(), message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID userId) {

	}

}
