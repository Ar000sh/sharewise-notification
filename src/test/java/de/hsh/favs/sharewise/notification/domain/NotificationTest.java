package de.hsh.favs.sharewise.notification.domain;

import static org.assertj.core.api.Assertions.assertThat;

import de.hsh.favs.sharewise.notification.MutableClock;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTest {

	static final Instant NOW = MutableClock.START;

	UserId alice = new UserId(UUID.randomUUID());

	UserId bob = new UserId(UUID.randomUUID());

	GroupId group = new GroupId(UUID.randomUUID());

	Notification entry = Notification.notify(alice, NotificationType.MEMBER_JOINED, group, "Mallorca 2027", bob,
			UUID.randomUUID(), NOW);

	@Test
	void anEntryIsUnreadUntilItIsMarkedRead() {
		// given
		assertThat(entry.isRead()).isFalse();
		assertThat(entry.readAt()).isNull();

		// when
		entry.markRead(NOW.plusSeconds(10));

		// then
		assertThat(entry.isRead()).isTrue();
		assertThat(entry.readAt()).isEqualTo(NOW.plusSeconds(10));
	}

	@Test
	void markingReadTwiceKeepsTheFirstTime() {
		// given
		entry.markRead(NOW.plusSeconds(10));

		// when
		entry.markRead(NOW.plusSeconds(99));

		// then
		assertThat(entry.readAt()).isEqualTo(NOW.plusSeconds(10));
	}

	@Test
	void theFactoryKeepsWhatHappenedToWhomAndWhere() {
		assertThat(entry.recipient()).isEqualTo(alice);
		assertThat(entry.actor()).contains(bob);
		assertThat(entry.type()).isEqualTo(NotificationType.MEMBER_JOINED);
		assertThat(entry.groupId()).isEqualTo(group);
		assertThat(entry.groupName()).isEqualTo("Mallorca 2027");
		assertThat(entry.occurredAt()).isEqualTo(NOW);
	}

	@Test
	void anEntryCanHaveNoActor() {
		// when
		Notification left = Notification.notify(alice, NotificationType.MEMBER_LEFT, group, "Mallorca 2027", null,
				alice.value(), NOW);

		// then
		assertThat(left.actor()).isEmpty();
	}

	@Test
	void whatWasNotDoneKeepsWhatWasTriedAndWhyItFailed() {
		// when
		Notification rejected = Notification.notDone(alice, NotificationType.EXPENSE_REJECTED, group, "Mallorca 2027",
				"Dinner", "RECORD", "GROUP_NOT_OPEN", UUID.randomUUID(), NOW);

		// then
		assertThat(rejected.expenseTitle()).isEqualTo("Dinner");
		assertThat(rejected.change()).isEqualTo("RECORD");
		assertThat(rejected.reason()).isEqualTo("GROUP_NOT_OPEN");
		assertThat(rejected.actor()).isEmpty();
	}

}
