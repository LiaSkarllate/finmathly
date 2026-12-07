package dev.liaskarllate.finmathly.calculation.access;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class AccessConfiguration {

    /** The scope that every operation of the calculation service needs. */
    public static final String SCOPE = "calculation:read";

    private static final String AUTHORITY_PREFIX = "SCOPE_";

    /**
     * Opens the health check and asks every other call for a valid access
     * token with the scope of the calculation. The signature, the expiry, the
     * issuer and the audience of the token are checked by the decoder that
     * Spring Boot builds from the settings of the environment.
     */
    @Bean
    SecurityFilterChain accessToTheApi(HttpSecurity http, AccessProblems problems, CorsConfigurationSource callsOfTheFrontend)
            throws Exception {
        return http
                // The API accepts no credential that a browser attaches by
                // itself, so no other site can forge a call, and it keeps no session.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(cors -> cors.configurationSource(callsOfTheFrontend))
                .authorizeHttpRequests(calls -> calls
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().hasAuthority(AUTHORITY_PREFIX + SCOPE))
                .oauth2ResourceServer(server -> server
                        .jwt(token -> token.jwtAuthenticationConverter(callerOfTheAccessToken()))
                        .authenticationEntryPoint(problems)
                        .accessDeniedHandler(problems))
                .exceptionHandling(failures -> failures.authenticationEntryPoint(problems).accessDeniedHandler(problems))
                .build();
    }

    // Reads the scopes of the caller only from the scope claim that RFC 9068 sets.
    private static JwtAuthenticationConverter callerOfTheAccessToken() {
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        scopes.setAuthoritiesClaimName("scope");
        scopes.setAuthorityPrefix(AUTHORITY_PREFIX);

        JwtAuthenticationConverter caller = new JwtAuthenticationConverter();
        caller.setJwtGrantedAuthoritiesConverter(scopes);
        return caller;
    }

    // The frontend may have another address than the API, and a browser sends
    // it a call of another address only if the API allows that address.
    @Bean
    CorsConfigurationSource callsOfTheFrontend(@Value("${finmathly.cors.allowed-origins}") List<String> addressesOfTheFrontend) {
        CorsConfiguration frontend = new CorsConfiguration();
        frontend.setAllowedOrigins(addressesOfTheFrontend);
        frontend.setAllowedMethods(List.of("GET"));
        frontend.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION));

        UrlBasedCorsConfigurationSource everyPath = new UrlBasedCorsConfigurationSource();
        everyPath.registerCorsConfiguration("/**", frontend);
        return everyPath;
    }
}
