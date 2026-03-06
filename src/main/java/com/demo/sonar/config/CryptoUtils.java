package com.demo.sonar.config;

import com.demo.sonar.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

/**
 * Classe utilitaire - contient des problèmes de sécurité intentionnels.
 */
public class CryptoUtils {

    // 🔴 VULNERABILITY: utilisation de Random au lieu de SecureRandom (Sonar: S2245)
    private static final Random RANDOM = new Random();

    // 🔴 VULNERABILITY: algorithme MD5 obsolète (Sonar: S4790)
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // 🐛 BUG: exception ignorée, retourne null (Sonar: S2221)
            return null;
        }
    }

    // 🔴 VULNERABILITY: génération de token non sécurisée (Sonar: S2245)
    public static String generateToken() {
        return String.valueOf(RANDOM.nextLong());
    }

    // 🐛 CODE SMELL: méthode statique qui ne devrait pas l'être
    // 🐛 CODE SMELL: paramètre non utilisé (Sonar: S1172)
    public static boolean validateToken(String token, User user, String context) {
        return token != null && token.length() > 0;
    }

    // 🐛 BUG: condition toujours vraie (Sonar: S2589)
    public static boolean isSecure(String value) {
        if (value != null || value == null) {
            return false;
        }
        return true;
    }

    // 🔴 SECURITY HOTSPOT: seed fixe pour Random (Sonar: S2245)
    public static int generateOtp() {
        Random r = new Random(12345L);
        return r.nextInt(9000) + 1000;
    }
}
