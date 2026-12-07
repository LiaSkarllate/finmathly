package dev.liaskarllate.finmathly.calculation.access;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.nimbusds.jose.JWSAlgorithm;

import dev.liaskarllate.finmathly.calculation.access.TestIdentityProvider.AccessToken;

@SpringBootTest
@AutoConfigureMockMvc
class AccessTokenCheckIT {

    private static final TestIdentityProvider PROVIDER = TestIdentityProvider.start();
    private static final String NOTHING = "/calculation/nothing";
    private static final String FRONTEND = "http://localhost:3000";

    @DynamicPropertySource
    static void readTheKeysThatTheTestProviderPublishes(DynamicPropertyRegistry settings) {
        settings.add("spring.security.oauth2.resourceserver.jwt.jwk-set-uri", PROVIDER::jwkSetUri);
    }

    @Autowired
    private MockMvc mvc;

    private ResultActions call(AccessToken token) throws Exception {
        return mvc.perform(get(NOTHING).header(HttpHeaders.AUTHORIZATION, "Bearer " + token.sign()));
    }

    private void assertUnauthenticated(ResultActions response) throws Exception {
        response.andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/unauthenticated"))
                .andExpect(jsonPath("$.status").value(401));
    }

    private void assertForbidden(ResultActions response) throws Exception {
        response.andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("/problems/forbidden"))
                .andExpect(jsonPath("$.scope").value("calculation:read"));
    }

    @Test
    void aCallWithoutAnAccessTokenReceives401() throws Exception {
        assertUnauthenticated(mvc.perform(get(NOTHING)));
    }

    @Test
    void aValidTokenWithTheScopeOfTheCalculationReachesTheService() throws Exception {
        call(PROVIDER.tokenWith("calculation:read"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/not-found"));
    }

    @Test
    void aTokenSignedWithAKeyThatTheProviderDidNotPublishReceives401() throws Exception {
        assertUnauthenticated(call(PROVIDER.tokenWith("calculation:read").signedBy(TestIdentityProvider.newKey())));
    }

    @Test
    void aTokenSignedWithAnAlgorithmThatTheServiceDoesNotExpectReceives401() throws Exception {
        assertUnauthenticated(call(PROVIDER.tokenWith("calculation:read").signedWith(JWSAlgorithm.RS512)));
    }

    @Test
    void anExpiredTokenReceives401() throws Exception {
        assertUnauthenticated(call(PROVIDER.tokenWith("calculation:read").claim("exp", Date.from(Instant.now().minusSeconds(300)))));
    }

    @Test
    void aTokenUsedBeforeItsNotBeforeTimeReceives401() throws Exception {
        assertUnauthenticated(call(PROVIDER.tokenWith("calculation:read").claim("nbf", Date.from(Instant.now().plusSeconds(300)))));
    }

    @Test
    void aTokenOfAnotherIssuerReceives401() throws Exception {
        assertUnauthenticated(call(PROVIDER.tokenWith("calculation:read").claim("iss", "https://identity.test/another")));
    }

    @Test
    void aTokenForAnotherAudienceReceives401() throws Exception {
        assertUnauthenticated(call(PROVIDER.tokenWith("calculation:read").claim("aud", List.of("another-api"))));
    }

    @Test
    void aTokenWithoutTheScopeOfTheCalculationReceives403AndTheNameOfThatScope() throws Exception {
        assertForbidden(call(PROVIDER.tokenWith("registry:read registry:write")));
    }

    @Test
    void theScopesComeOnlyFromTheScopeClaim() throws Exception {
        assertForbidden(call(PROVIDER.tokenWith("").claim("scp", List.of("calculation:read"))));
    }

    @Test
    void theHealthCheckNeedsNoAccessToken() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void aBrowserMaySendACallOfTheFrontendWithItsAccessToken() throws Exception {
        mvc.perform(options("/calculation/securities")
                        .header(HttpHeaders.ORIGIN, FRONTEND)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, FRONTEND))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "authorization"));
    }

    @Test
    void aBrowserRefusesACallOfAnotherSite() throws Exception {
        mvc.perform(options("/calculation/securities")
                        .header(HttpHeaders.ORIGIN, "https://another.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }
}
