package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.messaging.IncomingMessage;
import de.hsh.favs.sharewise.messaging.MessageHandler;
import de.hsh.favs.sharewise.notification.domain.GroupId;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Tells the inviter that the invitation was turned down. */
@Component
class InvitationDeclinedHandler implements MessageHandler {

	private final NotificationService notifications;

	InvitationDeclinedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.invitation-declined";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notify(new UserId(body.invitedBy()), NotificationType.INVITATION_DECLINED,
				new GroupId(body.groupId()), body.groupName(), new UserId(body.invitee()), body.invitationId(),
				message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID invitationId, UUID invitee, UUID invitedBy) {

	}

}
