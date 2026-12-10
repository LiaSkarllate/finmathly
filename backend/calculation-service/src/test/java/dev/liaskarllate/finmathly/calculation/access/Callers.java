package dev.liaskarllate.finmathly.calculation.access;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** The users that call the API in a test, each already past the check of its access token. */
public final class Callers {

    private Callers() {
    }

    /** A user who calculates prices. */
    public static RequestPostProcessor calculator() {
        return SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("SCOPE_calculation:read"));
    }

    /** A user who only reads and changes the registry. */
    public static RequestPostProcessor registrarWithoutTheScopeOfTheCalculation() {
        return SecurityMockMvcRequestPostProcessors.jwt()
                .authorities(new SimpleGrantedAuthority("SCOPE_registry:read"), new SimpleGrantedAuthority("SCOPE_registry:write"));
    }
}
