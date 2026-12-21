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
 * Tells the person who asked to leave, to remove a member or to archive that it was
 * refused. Nobody sends this message before group is a service.
 */
@Component
class MembershipChangeRefusedHandler implements MessageHandler {

	private final NotificationService notifications;

	MembershipChangeRefusedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.membership-change-refused";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notDone(new UserId(body.userId()), NotificationType.MEMBERSHIP_CHANGE_REFUSED,
				new GroupId(body.groupId()), body.groupName(), null, body.change(), body.reason(), body.groupId(),
				message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID userId, String change, String reason) {

	}

}
