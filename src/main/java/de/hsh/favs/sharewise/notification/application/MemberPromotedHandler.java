package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.messaging.IncomingMessage;
import de.hsh.favs.sharewise.messaging.MessageHandler;
import de.hsh.favs.sharewise.notification.domain.GroupId;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Tells a member that an admin made them an admin. */
@Component
class MemberPromotedHandler implements MessageHandler {

	private final NotificationService notifications;

	MemberPromotedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.member-promoted";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notify(new UserId(body.userId()), NotificationType.MEMBER_PROMOTED,
				new GroupId(body.groupId()), body.groupName(), new UserId(body.promotedBy()), body.userId(),
				message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID userId, UUID promotedBy) {

	}

}
