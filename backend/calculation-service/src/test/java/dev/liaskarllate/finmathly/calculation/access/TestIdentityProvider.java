package dev.liaskarllate.finmathly.calculation.access;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;

/**
 * Stands in for the identity provider in a test: it publishes the public key
 * of a key pair made for the test, and signs access tokens with the private one.
 */
final class TestIdentityProvider {

    static final String ISSUER = "https://identity.test/finmathly";
    static final String AUDIENCE = "finmathly-api";

    private static final String KEY_ID = "test-key";

    private final RSAKey key = newKey();
    private final HttpServer server;

    private TestIdentityProvider(HttpServer server) {
        this.server = server;
    }

    static TestIdentityProvider start() {
        try {
            TestIdentityProvider provider = new TestIdentityProvider(HttpServer.create(new InetSocketAddress("localhost", 0), 0));
            byte[] publishedKeys = new JWKSet(provider.key.toPublicJWK()).toString().getBytes(StandardCharsets.UTF_8);

            provider.server.createContext("/jwks", call -> {
                call.getResponseHeaders().add("Content-Type", "application/json");
                call.sendResponseHeaders(200, publishedKeys.length);
                call.getResponseBody().write(publishedKeys);
                call.close();
            });
            provider.server.start();
            return provider;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static RSAKey newKey() {
        try {
            return new RSAKeyGenerator(2048).keyID(KEY_ID).generate();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    String jwkSetUri() {
        return "http://localhost:" + server.getAddress().getPort() + "/jwks";
    }

    /** Starts a token that passes every check and carries the given scopes, for a test to break one thing in it. */
    AccessToken tokenWith(String scope) {
        return new AccessToken(scope);
    }

    final class AccessToken {

        private final JWTClaimsSet.Builder claims;
        private JWSAlgorithm algorithm = JWSAlgorithm.RS256;
        private RSAKey signingKey = key;

        private AccessToken(String scope) {
            Instant now = Instant.now();
            claims = new JWTClaimsSet.Builder()
                    .issuer(ISSUER)
                    .audience(AUDIENCE)
                    .subject("6f1c7a52")
                    .claim("preferred_username", "maria")
                    .claim("scope", scope)
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(now.plusSeconds(300)));
        }

        AccessToken claim(String name, Object value) {
            claims.claim(name, value);
            return this;
        }

        AccessToken signedBy(RSAKey anotherKey) {
            signingKey = anotherKey;
            return this;
        }

        AccessToken signedWith(JWSAlgorithm anotherAlgorithm) {
            algorithm = anotherAlgorithm;
            return this;
        }

        String sign() {
            try {
                SignedJWT token = new SignedJWT(new JWSHeader.Builder(algorithm).keyID(KEY_ID).build(), claims.build());
                token.sign(new RSASSASigner(signingKey));
                return token.serialize();
            } catch (JOSEException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
