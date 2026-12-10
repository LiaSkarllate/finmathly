package dev.liaskarllate.finmathly.registry.access;

import java.util.stream.Stream;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** The users that call the API in a test, each already past the check of its access token. */
public final class Callers {

    private Callers() {
    }

    /** A user named maria, who reads and changes the registry. */
    public static RequestPostProcessor registrar() {
        return registrar("maria");
    }

    public static RequestPostProcessor registrar(String userName) {
        return caller(userName, Scope.REGISTRY_READ, Scope.REGISTRY_WRITE);
    }

    /** A user named joao, who only reads the registry. */
    public static RequestPostProcessor reader() {
        return caller("joao", Scope.REGISTRY_READ);
    }

    private static RequestPostProcessor caller(String userName, Scope... scopes) {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .jwt(token -> token.subject(userName))
                .authorities(Stream.of(scopes)
                        .map(scope -> new SimpleGrantedAuthority(Scope.AUTHORITY_PREFIX + scope.getName()))
                        .toArray(GrantedAuthority[]::new));
    }
}
