package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.messaging.IncomingMessage;
import de.hsh.favs.sharewise.messaging.MessageHandler;
import de.hsh.favs.sharewise.notification.domain.GroupId;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Tells a person that an admin removed them from the group (J11). */
@Component
class MemberRemovedHandler implements MessageHandler {

	private final NotificationService notifications;

	MemberRemovedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.member-removed";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notify(new UserId(body.userId()), NotificationType.MEMBER_REMOVED,
				new GroupId(body.groupId()), body.groupName(), new UserId(body.removedBy()), body.userId(),
				message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID userId, UUID removedBy) {

	}

}
