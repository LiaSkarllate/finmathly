package dev.liaskarllate.finmathly.calculation.access;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// The check of the access token runs before any controller, so its failures
// are handed to the handler of the controllers, which writes every error.
@Component
class AccessProblems implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final AuthenticationEntryPoint bearerChallenge = new BearerTokenAuthenticationEntryPoint();
    private final HandlerExceptionResolver problemHandler;

    AccessProblems(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver problemHandler) {
        this.problemHandler = problemHandler;
    }

    @Override
    public void commence(HttpServletRequest call, HttpServletResponse response, AuthenticationException unauthenticated)
            throws IOException, ServletException {
        // RFC 6750 requires the WWW-Authenticate header in the response to a call without a valid token.
        bearerChallenge.commence(call, response, unauthenticated);
        problemHandler.resolveException(call, response, null, unauthenticated);
    }

    @Override
    public void handle(HttpServletRequest call, HttpServletResponse response, AccessDeniedException forbidden) {
        problemHandler.resolveException(call, response, null, forbidden);
    }
}
