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
 * Tells everybody involved in a removed expense, except the person who removed it (J6).
 */
@Component
class ExpenseRemovedHandler implements MessageHandler {

	private final NotificationService notifications;

	ExpenseRemovedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "expense.removed";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		for (UserId person : InvolvedPeople.without(body.removedBy(), List.of(body.paidBy()), body.shares())) {
			notifications
				.record(Notification.notify(person, NotificationType.EXPENSE_REMOVED, new GroupId(body.groupId()),
						body.groupName(), new UserId(body.removedBy()), body.expenseId(), message.occurredAt()));
		}
	}

	/** The fields of the message this service needs. */
	private record Body(UUID expenseId, UUID groupId, String groupName, UUID removedBy, UUID paidBy,
			List<InvolvedPeople.Share> shares) {

	}

}
