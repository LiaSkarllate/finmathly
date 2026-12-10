package dev.liaskarllate.finmathly.registry.access;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class CallerOfTheAccessTokenTest {

    private final AccessConfiguration configuration = new AccessConfiguration();

    private static Jwt.Builder token() {
        return Jwt.withTokenValue("token").header("alg", "RS256").subject("6f1c7a52");
    }

    private JwtAuthenticationToken callerOf(Jwt.Builder token, String usernameClaim) {
        Converter<Jwt, JwtAuthenticationToken> reader = configuration.callerOfTheAccessToken(usernameClaim);
        return reader.convert(token.build());
    }

    @Test
    void theUserNameComesFromTheConfiguredClaim() {
        assertThat(callerOf(token().claim("preferred_username", "maria"), "preferred_username").getName()).isEqualTo("maria");
        assertThat(callerOf(token().claim("preferred_username", "maria").claim("email", "maria@bank.test"), "email").getName())
                .isEqualTo("maria@bank.test");
    }

    @Test
    void aTokenWithoutTheConfiguredClaimNamesTheUserByItsSubject() {
        assertThat(callerOf(token(), "preferred_username").getName()).isEqualTo("6f1c7a52");
    }

    @Test
    void eachScopeOfTheScopeClaimIsGrantedToTheCaller() {
        JwtAuthenticationToken caller = callerOf(token().claim("scope", "calculation:read registry:read"), "preferred_username");

        assertThat(caller.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("SCOPE_calculation:read", "SCOPE_registry:read");
        assertThat(Scope.REGISTRY_READ.isGrantedTo(caller)).isTrue();
        assertThat(Scope.REGISTRY_WRITE.isGrantedTo(caller)).isFalse();
    }
}
