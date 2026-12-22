package de.hsh.favs.sharewise.notification.domain;

import java.util.Objects;
import java.util.UUID;

/** Identity of a group; the group service owns the group. */
public record GroupId(UUID value) {

	public GroupId {
		Objects.requireNonNull(value, "value");
	}

}
