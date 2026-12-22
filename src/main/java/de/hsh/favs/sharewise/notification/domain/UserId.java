package de.hsh.favs.sharewise.notification.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Identity of a person: the subject of their token. The account service owns the rest.
 */
public record UserId(UUID value) {

	public UserId {
		Objects.requireNonNull(value, "value");
	}

}
