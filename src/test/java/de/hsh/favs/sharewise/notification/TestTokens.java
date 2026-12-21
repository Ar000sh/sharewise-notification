package de.hsh.favs.sharewise.notification;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.time.Instant;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Access tokens for tests, signed with a key of their own that only the test context
 * accepts. The service's repository has no Keycloak realm and no sign-up, so it cannot
 * ask Keycloak for a token; the whole security chain still runs, including the check of
 * the signature (conventions 02 of the sharewise repository). Real Keycloak tokens are
 * proved by the end-to-end run there.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestTokens {

	private static final RSAKey KEY = newKey();

	@Bean
	JwtDecoder testJwtDecoder() throws JOSEException {
		return NimbusJwtDecoder.withPublicKey(KEY.toRSAPublicKey()).build();
	}

	/** The {@code Authorization} header of a signed-in person. */
	public static String bearer(UserId user) {
		return bearerWithSubject(user.value().toString());
	}

	/** A validly signed token with any subject, or none when {@code subject} is null. */
	public static String bearerWithSubject(String subject) {
		return sign(KEY, subject);
	}

	/** A token somebody else signed. */
	public static String bearerSignedWithAnotherKey(UserId user) {
		return sign(newKey(), user.value().toString());
	}

	private static String sign(RSAKey key, String subject) {
		Instant now = Instant.now();
		JwtClaimsSet.Builder claims = JwtClaimsSet.builder().issuedAt(now).expiresAt(now.plusSeconds(600));
		if (subject != null) {
			claims.subject(subject);
		}
		var encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
		return "Bearer " + encoder.encode(JwtEncoderParameters.from(claims.build())).getTokenValue();
	}

	private static RSAKey newKey() {
		try {
			return new RSAKeyGenerator(2048).keyID("test").generate();
		}
		catch (JOSEException ex) {
			throw new IllegalStateException(ex);
		}
	}

}
