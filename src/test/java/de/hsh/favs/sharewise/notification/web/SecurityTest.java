package de.hsh.favs.sharewise.notification.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.hsh.favs.sharewise.notification.ServiceIntegrationTest;
import de.hsh.favs.sharewise.notification.TestTokens;
import de.hsh.favs.sharewise.notification.domain.UserId;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Who gets past the security chain. The path does not exist, so 404 means "let through".
 */
@ServiceIntegrationTest
class SecurityTest {

	@Autowired
	MockMvc mvc;

	UserId alice = new UserId(UUID.randomUUID());

	@Test
	void withoutATokenIs401() throws Exception {
		isUnauthenticated(mvc.perform(get("/nothing")));
	}

	@Test
	void aTokenSignedWithAnotherKeyIs401() throws Exception {
		isUnauthenticated(call(TestTokens.bearerSignedWithAnotherKey(alice)));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = "service-account-x")
	void aSubjectThatIsNotAUuidIs401(String subject) throws Exception {
		isUnauthenticated(call(TestTokens.bearerWithSubject(subject)));
	}

	@Test
	void aValidTokenPassesTheSecurityChain() throws Exception {
		call(TestTokens.bearer(alice)).andExpect(status().isNotFound());
	}

	@Test
	void healthNeedsNoToken() throws Exception {
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

	private ResultActions call(String authorization) throws Exception {
		return mvc.perform(get("/nothing").header("Authorization", authorization));
	}

	private static void isUnauthenticated(ResultActions answer) throws Exception {
		answer.andExpect(status().isUnauthorized())
			.andExpect(content().contentTypeCompatibleWith("application/problem+json"))
			.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
	}

}
