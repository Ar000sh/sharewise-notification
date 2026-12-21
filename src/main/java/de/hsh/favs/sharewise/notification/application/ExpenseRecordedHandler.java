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
 * Tells everybody involved in an expense that somebody recorded it: the participants and
 * the payer, but not the recorder, who knows (J4).
 */
@Component
class ExpenseRecordedHandler implements MessageHandler {

	private final NotificationService notifications;

	ExpenseRecordedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "expense.recorded";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		for (UserId person : InvolvedPeople.without(body.recordedBy(), List.of(body.paidBy()), body.shares())) {
			notifications
				.record(Notification.notify(person, NotificationType.EXPENSE_RECORDED, new GroupId(body.groupId()),
						body.groupName(), new UserId(body.recordedBy()), body.expenseId(), message.occurredAt()));
		}
	}

	/** The fields of the message this service needs. */
	private record Body(UUID expenseId, UUID groupId, String groupName, UUID paidBy, UUID recordedBy,
			List<InvolvedPeople.Share> shares) {

	}

}
