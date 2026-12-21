package de.hsh.favs.sharewise.notification.web;

import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationType;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.time.Instant;
import java.util.UUID;

/**
 * One inbox entry. {@code actorId} is null when nobody else did it; the page asks account
 * for the name. {@code expenseTitle}, {@code change} and {@code reason} are null unless
 * the entry says that something was not done.
 */
record NotificationResponse(UUID id, NotificationType type, Instant occurredAt, Instant readAt, UUID actorId,
		GroupRefResponse group, UUID reference, String expenseTitle, String change, String reason) {

	static NotificationResponse of(Notification entry) {
		return new NotificationResponse(entry.id().value(), entry.type(), entry.occurredAt(), entry.readAt(),
				entry.actor().map(UserId::value).orElse(null),
				new GroupRefResponse(entry.groupId().value(), entry.groupName()), entry.reference(),
				entry.expenseTitle(), entry.change(), entry.reason());
	}

}
