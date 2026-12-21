package de.hsh.favs.sharewise.notification.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * One thing that happened that a person should hear about, kept in their inbox. Aggregate
 * root of the notification context. It stores the ids of people, never their names: those
 * can change, so the page asks account for them. The group's name comes with the message
 * and is stored, because groups cannot be renamed. It is immutable except for
 * {@code readAt}.
 */
@Entity
@Table(name = "notifications")
public class Notification {

	@Id
	private UUID id;

	@Column(name = "recipient_id", nullable = false)
	private UUID recipientId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private NotificationType type;

	@Column(name = "group_id", nullable = false)
	private UUID groupId;

	@Column(name = "group_name", nullable = false)
	private String groupName;

	/** Null when nobody else did it. */
	@Column(name = "actor_id")
	private UUID actorId;

	/**
	 * What the entry points at: a person, an invitation, an expense, a settlement payment
	 * or the group, depending on the type.
	 */
	@Column(nullable = false)
	private UUID reference;

	/** The title of an expense that was not saved; no other entry has one. */
	@Column(name = "expense_title")
	private String expenseTitle;

	/** What was tried and did not happen, as the sender names it. */
	private String change;

	/** Why it did not happen: a code the page turns into a sentence. */
	private String reason;

	@Column(name = "occurred_at", nullable = false)
	private Instant occurredAt;

	@Column(name = "read_at")
	private Instant readAt;

	protected Notification() {
	}

	/**
	 * A new, unread entry for {@code recipient} about something that happened.
	 * @param actor who did it; null when the recipient did it themselves or nobody did (a
	 * group archived automatically)
	 */
	public static Notification notify(UserId recipient, NotificationType type, GroupId groupId, String groupName,
			UserId actor, UUID reference, Instant occurredAt) {
		Notification notification = new Notification();
		notification.id = UUID.randomUUID();
		notification.recipientId = recipient.value();
		notification.type = type;
		notification.groupId = groupId.value();
		notification.groupName = groupName;
		notification.actorId = actor == null ? null : actor.value();
		notification.reference = reference;
		notification.occurredAt = occurredAt;
		return notification;
	}

	/**
	 * A new, unread entry for the person who tried something that did not happen.
	 * {@code change} and {@code reason} are kept as the sender wrote them: a value this
	 * service does not know yet is no error.
	 * @param expenseTitle null unless it was about an expense
	 */
	public static Notification notDone(UserId recipient, NotificationType type, GroupId groupId, String groupName,
			String expenseTitle, String change, String reason, UUID reference, Instant occurredAt) {
		Notification notification = notify(recipient, type, groupId, groupName, null, reference, occurredAt);
		notification.expenseTitle = expenseTitle;
		notification.change = change;
		notification.reason = reason;
		return notification;
	}

	/** Marks the entry read. Reading twice keeps the first time. */
	public void markRead(Instant now) {
		if (readAt == null) {
			readAt = now;
		}
	}

	public boolean isRead() {
		return readAt != null;
	}

	public NotificationId id() {
		return new NotificationId(id);
	}

	public UserId recipient() {
		return new UserId(recipientId);
	}

	public NotificationType type() {
		return type;
	}

	public GroupId groupId() {
		return new GroupId(groupId);
	}

	public String groupName() {
		return groupName;
	}

	/** Who did it; empty when nobody else did. */
	public Optional<UserId> actor() {
		return Optional.ofNullable(actorId).map(UserId::new);
	}

	public UUID reference() {
		return reference;
	}

	public String expenseTitle() {
		return expenseTitle;
	}

	public String change() {
		return change;
	}

	public String reason() {
		return reason;
	}

	public Instant occurredAt() {
		return occurredAt;
	}

	public Instant readAt() {
		return readAt;
	}

}
