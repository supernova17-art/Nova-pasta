package com.novapasta.school.util;

import java.security.SecureRandom;

/**
 * Gerador simples de identificadores.
 *
 * <p>Produz ids com prefixo e uma parte aleatória em "base32" (alfabeto sem caracteres ambíguos).
 * Exemplos: {@code STU-...}, {@code CRS-...}, {@code ENR-...}.</p>
 */
public final class Ids {
  private static final SecureRandom RNG = new SecureRandom();
  private static final char[] ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();

  private Ids() {}

  public static String newId(String prefix) {
    String p = prefix == null ? "ID" : prefix.trim().toUpperCase();
    return p + "-" + randomBase32(10);
  }

  private static String randomBase32(int len) {
    StringBuilder sb = new StringBuilder(len);
    for (int i = 0; i < len; i++) {
      sb.append(ALPHABET[RNG.nextInt(ALPHABET.length)]);
    }
    return sb.toString();
  }
}
