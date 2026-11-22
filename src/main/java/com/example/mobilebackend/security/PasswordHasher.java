package com.example.mobilebackend.security;

import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Mismo algoritmo que PasswordHasher de la app (PBKDF2WithHmacSHA256, 120.000 iteraciones,
 * clave de 256 bits, sal de 16 bytes, Base64 sin saltos de línea).
 */
@Component
public class PasswordHasher {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_SIZE = 16;

    private final SecureRandom secureRandom = new SecureRandom();

    public record Hash(String hash, String salt) {
    }

    public Hash crearHash(String password) {
        byte[] salt = new byte[SALT_SIZE];
        secureRandom.nextBytes(salt);
        byte[] hash = generar(password, salt);
        return new Hash(Base64.getEncoder().encodeToString(hash), Base64.getEncoder().encodeToString(salt));
    }

    public boolean verificar(String password, String hashGuardado, String salGuardada) {
        byte[] salt = Base64.getDecoder().decode(salGuardada);
        byte[] esperado = Base64.getDecoder().decode(hashGuardado);
        // Comparación en tiempo constante.
        return MessageDigest.isEqual(esperado, generar(password, salt));
    }

    private byte[] generar(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la contraseña", e);
        } finally {
            spec.clearPassword();
        }
    }
}
