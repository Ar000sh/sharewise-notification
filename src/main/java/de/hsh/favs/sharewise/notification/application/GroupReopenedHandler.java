package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.messaging.IncomingMessage;
import de.hsh.favs.sharewise.messaging.MessageHandler;
import de.hsh.favs.sharewise.notification.domain.GroupId;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Tells every member except the admin that the group is open again (J12b). */
@Component
class GroupReopenedHandler implements MessageHandler {

	private final NotificationService notifications;

	GroupReopenedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.reopened";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		for (UUID member : body.activeMembers()) {
			if (!member.equals(body.reopenedBy())) {
				notifications.record(Notification.notify(new UserId(member), NotificationType.GROUP_REOPENED,
						new GroupId(body.groupId()), body.groupName(), new UserId(body.reopenedBy()), body.groupId(),
						message.occurredAt()));
			}
		}
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID reopenedBy, List<UUID> activeMembers) {

	}

}
