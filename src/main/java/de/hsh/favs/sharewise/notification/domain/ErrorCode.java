package de.hsh.favs.sharewise.notification.domain;

/**
 * The error codes of the API contract (docs/api/openapi.yaml of the sharewise repository)
 * that this service answers, with their HTTP status.
 */
public enum ErrorCode {

	BAD_REQUEST(400), UNAUTHENTICATED(401), NOTIFICATION_NOT_FOUND(404);

	private final int status;

	ErrorCode(int status) {
		this.status = status;
	}

	public int status() {
		return status;
	}

}
