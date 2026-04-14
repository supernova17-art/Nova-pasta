package com.novapasta.school.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hash e verificação de palavras-passe.
 *
 * <p>Implementa PBKDF2-HMAC-SHA256 com salt aleatório. O resultado é guardado em Base64 no {@code User}.</p>
 */
public final class PasswordHasher {
  private static final SecureRandom RNG = new SecureRandom();
  private static final int ITERATIONS = 120_000;
  private static final int KEY_BITS = 256;

  private PasswordHasher() {}

  public record Hash(String saltBase64, String hashBase64) {}

  public static Hash hash(char[] password) {
    byte[] salt = new byte[16];
    RNG.nextBytes(salt);
    byte[] hash = pbkdf2(password, salt);
    return new Hash(
        Base64.getEncoder().encodeToString(salt), Base64.getEncoder().encodeToString(hash));
  }

  public static boolean verify(char[] password, String saltBase64, String hashBase64) {
    if (password == null || saltBase64 == null || hashBase64 == null) return false;
    byte[] salt = Base64.getDecoder().decode(saltBase64);
    byte[] expected = Base64.getDecoder().decode(hashBase64);
    byte[] actual = pbkdf2(password, salt);
    return MessageDigest.isEqual(expected, actual);
  }

  private static byte[] pbkdf2(char[] password, byte[] salt) {
    try {
      PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS);
      SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
      return skf.generateSecret(spec).getEncoded();
    } catch (Exception e) {
      throw new IllegalStateException("Nao foi possivel validar palavra-passe.", e);
    }
  }
}
