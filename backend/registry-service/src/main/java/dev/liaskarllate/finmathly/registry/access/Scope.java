package dev.liaskarllate.finmathly.registry.access;

import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;

import jakarta.servlet.http.HttpServletRequest;

public enum Scope {

    REGISTRY_READ("registry:read"),
    REGISTRY_WRITE("registry:write");

    static final String AUTHORITY_PREFIX = "SCOPE_";

    private final String name;

    Scope(String name) {
        this.name = name;
    }

    /** Returns the scope that a call to the registry service needs: the one to read for a GET, and the one to write for a change. */
    public static Scope neededBy(HttpServletRequest call) {
        HttpMethod method = HttpMethod.valueOf(call.getMethod());
        return method == HttpMethod.GET || method == HttpMethod.HEAD ? REGISTRY_READ : REGISTRY_WRITE;
    }

    boolean isGrantedTo(Authentication caller) {
        return caller.getAuthorities().stream().anyMatch(granted -> granted.getAuthority().equals(AUTHORITY_PREFIX + name));
    }

    public String getName() {
        return name;
    }
}
