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

/** Tells every member except the admin that the group was closed for settlement (J12). */
@Component
class GroupClosedForSettlementHandler implements MessageHandler {

	private final NotificationService notifications;

	GroupClosedForSettlementHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "group.closed-for-settlement";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		for (UUID member : body.activeMembers()) {
			if (!member.equals(body.closedBy())) {
				notifications.record(Notification.notify(new UserId(member), NotificationType.GROUP_CLOSED,
						new GroupId(body.groupId()), body.groupName(), new UserId(body.closedBy()), body.groupId(),
						message.occurredAt()));
			}
		}
	}

	/** The fields of the message this service needs. */
	private record Body(UUID groupId, String groupName, UUID closedBy, List<UUID> activeMembers) {

	}

}
