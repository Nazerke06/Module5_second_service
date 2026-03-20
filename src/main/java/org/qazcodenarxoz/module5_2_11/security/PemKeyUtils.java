package org.qazcodenarxoz.module5_2_11.security;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.io.ByteArrayInputStream;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;


@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class PemKeyUtils {
    static RSAPublicKey readRsaPublicKey(byte[] pemBytes) {
        String pem = new String(pemBytes);

        try {
            if (pem.contains("BEGIN CERTIFICATE")) {
                CertificateFactory factory = CertificateFactory.getInstance("X.509");
                X509Certificate cert = (X509Certificate) factory.generateCertificate(new ByteArrayInputStream(pemBytes));
                PublicKey key = cert.getPublicKey();
                if (key instanceof RSAPublicKey rsa) {
                    return rsa;
                }
                throw new IllegalArgumentException("Certificate does not contain an RSA public key");
            }

            if (pem.contains("BEGIN PUBLIC KEY")) {
                String normalized = pem
                        .replace("-----BEGIN PUBLIC KEY-----", "")
                        .replace("-----END PUBLIC KEY-----", "")
                        .replaceAll("\\s", "");
                byte[] der = Base64.getDecoder().decode(normalized);
                KeyFactory kf = KeyFactory.getInstance("RSA");
                return (RSAPublicKey) kf.generatePublic(new X509EncodedKeySpec(der));
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to read RSA public key", e);
        }

        throw new IllegalArgumentException("Unsupported PEM format: expected CERTIFICATE or PUBLIC KEY");
    }
}
