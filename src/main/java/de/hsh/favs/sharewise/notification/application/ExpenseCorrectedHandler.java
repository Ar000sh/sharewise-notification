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
 * Tells everybody involved in the old or the new version of a corrected expense, except
 * the person who corrected it (R7).
 */
@Component
class ExpenseCorrectedHandler implements MessageHandler {

	private final NotificationService notifications;

	ExpenseCorrectedHandler(NotificationService notifications) {
		this.notifications = notifications;
	}

	@Override
	public String type() {
		return "expense.corrected";
	}

	@Override
	public void handle(IncomingMessage message) {
		Body body = message.payload(Body.class);
		for (UserId person : InvolvedPeople.without(body.correctedBy(), List.of(body.previousPaidBy(), body.paidBy()),
				body.previousShares(), body.shares())) {
			notifications
				.record(Notification.notify(person, NotificationType.EXPENSE_CORRECTED, new GroupId(body.groupId()),
						body.groupName(), new UserId(body.correctedBy()), body.expenseId(), message.occurredAt()));
		}
	}

	/** The fields of the message this service needs. */
	private record Body(UUID expenseId, UUID groupId, String groupName, UUID correctedBy, UUID previousPaidBy,
			List<InvolvedPeople.Share> previousShares, UUID paidBy, List<InvolvedPeople.Share> shares) {

	}

}
