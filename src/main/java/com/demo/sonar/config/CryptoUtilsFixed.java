package com.demo.sonar.config;

import com.demo.sonar.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * CryptoUtils - VERSION CORRIGÉE (branche fix).
 *
 * Note pour la démo — faux positif intentionnel :
 * SonarQube peut encore signaler hashPasswordSHA256() comme hotspot
 * car SHA-256 sans sel n'est pas recommandé pour les mots de passe.
 * C'est un exemple de règle à "Won't Fix" avec justification : dans ce
 * contexte de démo, on illustre le principe sans implémenter BCrypt complet.
 */
public class CryptoUtilsFixed {

    private static final Logger logger = LoggerFactory.getLogger(CryptoUtilsFixed.class);

    // ✅ FIX S2245: SecureRandom au lieu de Random
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CryptoUtilsFixed() {
        // Classe utilitaire, pas d'instanciation
    }

    // ✅ FIX S4790: SHA-256 au lieu de MD5
    // ⚠️ FAUX POSITIF INTENTIONNEL : Sonar peut encore signaler ce hotspot
    //    car SHA-256 seul n'est pas idéal pour les mots de passe (préférer BCrypt)
    //    → Bon exemple pour montrer le workflow "Won't Fix" en démo
    public static String hashPasswordSHA256(String password) {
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

    // ✅ FIX S2245: SecureRandom pour le token
    public static String generateToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    // ✅ FIX S1172: paramètre inutile supprimé
    public static boolean validateToken(String token) {
        return token != null && !token.isEmpty();
    }

    // ✅ FIX S2589: condition logique correcte
    public static boolean isSecure(String value) {
        return value != null && !value.isEmpty();
    }

    // ✅ FIX S2245: SecureRandom sans seed fixe
    public static int generateOtp() {
        return SECURE_RANDOM.nextInt(9000) + 1000;
    }
}
