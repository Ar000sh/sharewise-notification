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

/**
 * Tells every member except the admin that the group was archived (J13). An archive
 * nobody did tells everybody and names nobody.
 */
@Component
class GroupArchivedHandler implements MessageHandler {

	private final NotificationService notifications;

	GroupArchivedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.archived";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		UserId admin = body.archivedBy() == null ? null : new UserId(body.archivedBy());
		for (UUID member : body.activeMembers()) {
			if (!member.equals(body.archivedBy())) {
				notifications.record(Notification.notify(new UserId(member), NotificationType.GROUP_ARCHIVED,
						new GroupId(body.groupId()), body.groupName(), admin, body.groupId(), message.occurredAt()));
			}
		}
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID archivedBy, List<UUID> activeMembers) {

	}

}
