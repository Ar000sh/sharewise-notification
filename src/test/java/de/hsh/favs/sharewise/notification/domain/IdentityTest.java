package de.hsh.favs.sharewise.notification.domain;

import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

/**
 * An identity without a value is a mistake of the sender: the message must fail and land
 * in the dead-letter queue, not become an entry that says "Someone".
 */
class IdentityTest {

	@Test
	void aPersonNeedsAnId() {
		assertThatNullPointerException().isThrownBy(() -> new UserId(null));
	}

	@Test
	void aGroupNeedsAnId() {
		assertThatNullPointerException().isThrownBy(() -> new GroupId(null));
	}

}
