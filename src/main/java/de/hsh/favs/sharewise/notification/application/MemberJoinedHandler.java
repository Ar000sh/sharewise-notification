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
 * Tells the inviter that somebody joined through their invitation. The creator's own join
 * has no inviter.
 */
@Component
class MemberJoinedHandler implements MessageHandler {

	private final NotificationService notifications;

	MemberJoinedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.member-joined";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		if (body.invitedBy() == null) {
			return;
		}
		notifications.record(Notification.notify(new UserId(body.invitedBy()), NotificationType.MEMBER_JOINED,
				new GroupId(body.groupId()), body.groupName(), new UserId(body.userId()), body.userId(),
				message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID userId, UUID invitedBy) {

	}

}
