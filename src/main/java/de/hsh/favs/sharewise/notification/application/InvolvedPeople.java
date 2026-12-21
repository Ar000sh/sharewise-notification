package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Who hears about an expense: everybody who shares or paid it, once, but not the person
 * who acted, who knows.
 */
final class InvolvedPeople {

	/** A share as the messages carry it; the amount does not matter here. */
	record Share(UUID participantId) {

	}

	private InvolvedPeople() {
	}

	/**
	 * The people to tell.
	 * @param actor who acted and is left out
	 * @param payers who paid, in every version of the expense that counts
	 * @param shares who shares, in every version of the expense that counts
	 */
	@SafeVarargs
	static Set<UserId> without(UUID actor, List<UUID> payers, List<Share>... shares) {
		Set<UserId> involved = new LinkedHashSet<>();
		for (List<Share> version : shares) {
			version.forEach(share -> involved.add(new UserId(share.participantId())));
		}
		payers.forEach(payer -> involved.add(new UserId(payer)));
		involved.remove(new UserId(actor));
		return involved;
	}

}
