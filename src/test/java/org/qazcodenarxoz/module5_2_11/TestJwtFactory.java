package org.qazcodenarxoz.module5_2_11;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.interfaces.RSAPrivateKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

final class TestJwtFactory {
    private static final String KEYSTORE_PATH = "/keys/test-keystore.p12";
    private static final char[] KEYSTORE_PASSWORD = "changeit".toCharArray();
    private static final String KEY_ALIAS = "test";

    private TestJwtFactory() {
    }

    static String token(String username, long userId, String role, Duration ttl) {
        Instant now = Instant.now();
        Instant exp = now.plus(ttl);

        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(username)
                .claim("userId", userId)
                .claim("role", role)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(exp))
                .build();

        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
        try {
            jwt.sign(new RSASSASigner(loadPrivateKey()));
        } catch (JOSEException e) {
            throw new IllegalStateException("Failed to sign test JWT", e);
        }
        return jwt.serialize();
    }

    private static RSAPrivateKey loadPrivateKey() {
        try (InputStream is = TestJwtFactory.class.getResourceAsStream(KEYSTORE_PATH)) {
            if (is == null) {
                throw new IllegalStateException("Keystore not found: " + KEYSTORE_PATH);
            }
            KeyStore ks = KeyStore.getInstance("PKCS12");
            ks.load(is, KEYSTORE_PASSWORD);
            PrivateKey key = (PrivateKey) ks.getKey(KEY_ALIAS, KEYSTORE_PASSWORD);
            if (key instanceof RSAPrivateKey rsa) {
                return rsa;
            }
            throw new IllegalStateException("Not an RSA private key");
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load test private key", e);
        }
    }
}

