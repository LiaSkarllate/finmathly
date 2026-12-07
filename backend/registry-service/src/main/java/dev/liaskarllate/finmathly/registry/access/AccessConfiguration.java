package dev.liaskarllate.finmathly.registry.access;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class AccessConfiguration {

    /**
     * Opens the health check and asks every other call for a valid access
     * token with the scope of its operation. The signature, the expiry, the
     * issuer and the audience of the token are checked by the decoder that
     * Spring Boot builds from the settings of the environment.
     */
    @Bean
    SecurityFilterChain accessToTheApi(HttpSecurity http, AccessProblems problems,
            Converter<Jwt, JwtAuthenticationToken> callerOfTheAccessToken, CorsConfigurationSource callsOfTheFrontend)
            throws Exception {
        return http
                // The API accepts no credential that a browser attaches by
                // itself, so no other site can forge a call, and it keeps no session.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(cors -> cors.configurationSource(callsOfTheFrontend))
                .authorizeHttpRequests(calls -> calls
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().access((caller, call) -> new AuthorizationDecision(
                                Scope.neededBy(call.getRequest()).isGrantedTo(caller.get()))))
                .oauth2ResourceServer(server -> server
                        .jwt(token -> token.jwtAuthenticationConverter(callerOfTheAccessToken))
                        .authenticationEntryPoint(problems)
                        .accessDeniedHandler(problems))
                .exceptionHandling(failures -> failures.authenticationEntryPoint(problems).accessDeniedHandler(problems))
                .build();
    }

    /**
     * Reads the caller of an access token: its scopes, from the scope claim
     * that RFC 9068 sets, and its user name, from the claim that the
     * environment configures, or from the sub claim in a token without it.
     */
    @Bean
    Converter<Jwt, JwtAuthenticationToken> callerOfTheAccessToken(
            @Value("${finmathly.security.username-claim}") String usernameClaim) {
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        scopes.setAuthoritiesClaimName("scope");
        scopes.setAuthorityPrefix(Scope.AUTHORITY_PREFIX);

        return token -> {
            String userName = token.getClaimAsString(usernameClaim);
            return new JwtAuthenticationToken(token, scopes.convert(token), userName != null ? userName : token.getSubject());
        };
    }

    // The frontend may have another address than the API, and a browser hides
    // the headers of a response of another address unless the API exposes them.
    @Bean
    CorsConfigurationSource callsOfTheFrontend(@Value("${finmathly.cors.allowed-origins}") List<String> addressesOfTheFrontend) {
        CorsConfiguration frontend = new CorsConfiguration();
        frontend.setAllowedOrigins(addressesOfTheFrontend);
        frontend.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        frontend.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE, HttpHeaders.IF_MATCH,
                HttpHeaders.IF_NONE_MATCH));
        frontend.setExposedHeaders(List.of(HttpHeaders.ETAG, HttpHeaders.LOCATION));

        UrlBasedCorsConfigurationSource everyPath = new UrlBasedCorsConfigurationSource();
        everyPath.registerCorsConfiguration("/**", frontend);
        return everyPath;
    }
}
