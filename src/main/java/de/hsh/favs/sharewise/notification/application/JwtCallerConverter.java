package de.hsh.favs.sharewise.notification.application;

import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.List;
import java.util.UUID;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Component;

/**
 * Makes the token's subject, a {@link UserId}, the caller of the request. The service has
 * no accounts: it neither creates one nor looks up whether it is active, the account
 * module does. A subject that is missing or not a UUID is a 401, as in the modulith.
 */
@Component
class JwtCallerConverter implements Converter<Jwt, AbstractAuthenticationToken> {

	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		return new PreAuthenticatedAuthenticationToken(caller(jwt.getSubject()), jwt, List.of());
	}

	private static UserId caller(String subject) {
		if (subject == null) {
			throw new InvalidBearerTokenException("The token has no subject");
		}
		try {
			return new UserId(UUID.fromString(subject));
		}
		catch (IllegalArgumentException ex) {
			throw new InvalidBearerTokenException("The token's subject is not a user id", ex);
		}
	}

}
