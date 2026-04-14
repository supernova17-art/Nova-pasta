package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Utilizador do sistema (login).
 *
 * <p>Armazena {@code passwordHash} e {@code passwordSalt} (Base64) e o {@link Role}.
 * A validação de credenciais é feita em {@link com.novapasta.school.service.AuthService}.</p>
 */
public final class User implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  private final String username;
  private final String passwordHash;
  private final String passwordSalt;
  private final Role role;

  public User(String username, String passwordHash, String passwordSalt, Role role) {
    this.username = Objects.requireNonNull(username);
    this.passwordHash = Objects.requireNonNull(passwordHash);
    this.passwordSalt = Objects.requireNonNull(passwordSalt);
    this.role = Objects.requireNonNull(role);
  }

  public String username() {
    return username;
  }

  public String passwordHash() {
    return passwordHash;
  }

  public String passwordSalt() {
    return passwordSalt;
  }

  public Role role() {
    return role;
  }
}
