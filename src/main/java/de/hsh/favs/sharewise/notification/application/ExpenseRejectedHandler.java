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
 * Tells the person who recorded, corrected or removed an expense that it did not go
 * through. Nobody sends this message before expense is a service.
 */
@Component
class ExpenseRejectedHandler implements MessageHandler {

	private final NotificationService notifications;

	ExpenseRejectedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "expense.rejected";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		notifications.record(Notification.notDone(new UserId(body.actor()), NotificationType.EXPENSE_REJECTED,
				new GroupId(body.groupId()), body.groupName(), body.title(), body.change(), body.reason(),
				body.expenseId(), message.occurredAt()));
	}

	/** The fields of the message this service needs. */
	private record Body(UUID expenseId, UUID groupId, String groupName, String title, String change, UUID actor,
			String reason) {

	}

}
