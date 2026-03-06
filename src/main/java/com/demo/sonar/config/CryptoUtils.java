package com.demo.sonar.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class CryptoUtils {

    private static final Logger logger = LoggerFactory.getLogger(CryptoUtils.class);

    // ✅ FIX S2245: SecureRandom au lieu de Random
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CryptoUtils() {}

    // ✅ FIX S4790: SHA-256 au lieu de MD5
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            // ✅ FIX S2221: exception loggée et propagée
            logger.error("SHA-256 algorithm not available", e);
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    // ✅ FIX S2245: token sécurisé
    public static String generateToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    public static boolean validateToken(String token) {
        return token != null && !token.isEmpty();
    }

    // ✅ FIX S2589: condition logique correcte
    public static boolean isSecure(String value) {
        return value != null && !value.isEmpty();
    }

    // ✅ FIX S2245: pas de seed fixe
    public static int generateOtp() {
        return SECURE_RANDOM.nextInt(9000) + 1000;
    }
}
