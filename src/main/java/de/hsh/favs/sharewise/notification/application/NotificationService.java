package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.notification.domain.DomainException;
import de.hsh.favs.sharewise.notification.domain.ErrorCode;
import de.hsh.favs.sharewise.notification.domain.Notification;
import de.hsh.favs.sharewise.notification.domain.NotificationId;
import de.hsh.favs.sharewise.notification.domain.UserId;
import de.hsh.favs.sharewise.notification.persistence.NotificationRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Use cases of the inbox: store an entry, read the caller's entries, mark them read. Who
 * hears about which message is decided by the message handlers in this package.
 */
@Service
public class NotificationService {

	/** The entries and how many unread ones the person has in all. */
	public record NotificationList(long unreadCount, List<Notification> items) {

	}

	private final NotificationRepository notifications;

	private final Clock clock;

	NotificationService(NotificationRepository notifications, Clock clock) {
		this.notifications = notifications;
		this.clock = clock;
	}

	/**
	 * Stores the entry. A second delivery of the same message never gets here: the
	 * messaging library claims each message id first, in the same transaction.
	 */
	@Transactional
	public void record(Notification notification) {
		notifications.save(notification);
	}

	/**
	 * The caller's entries, newest first, together with how many unread ones the caller
	 * has in all.
	 * @param limit how many entries to return; the range 1 to 50 is checked by the
	 * controller, which owns the shape of the request
	 */
	@Transactional(readOnly = true)
	public NotificationList list(UserId caller, boolean unreadOnly, int limit) {
		List<Notification> entries = notifications.findInbox(caller.value(), unreadOnly, PageRequest.of(0, limit));
		return new NotificationList(notifications.countByRecipientIdAndReadAtIsNull(caller.value()), entries);
	}

	/**
	 * Marks one of the caller's entries read.
	 * @throws DomainException NOTIFICATION_NOT_FOUND for an unknown entry or one of
	 * another person
	 */
	@Transactional
	public void markRead(NotificationId id, UserId caller) {
		Notification notification = notifications.findByIdAndRecipientId(id.value(), caller.value())
			.orElseThrow(() -> new DomainException(ErrorCode.NOTIFICATION_NOT_FOUND, "Notification not found"));
		notification.markRead(clock.instant());
	}

	/** Marks all of the caller's unread entries read. */
	@Transactional
	public void markAllRead(UserId caller) {
		notifications.markAllRead(caller.value(), clock.instant());
	}

}
