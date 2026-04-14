package com.novapasta.school.service;

import com.novapasta.school.model.User;
import com.novapasta.school.model.Role;
import com.novapasta.school.persistence.SchoolData;
import com.novapasta.school.persistence.SchoolDataStore;
import com.novapasta.school.util.PasswordHasher;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Serviço de autenticação e gestão de utilizadores.
 *
 * <p>Opera sobre {@link com.novapasta.school.persistence.SchoolData} através do {@link SchoolDataStore}:
 * autentica (username + password) e expõe operações CRUD básicas para utilizadores.</p>
 */
public final class AuthService {
  private final SchoolDataStore store;

  public AuthService(SchoolDataStore store) {
    this.store = store;
  }

  public Optional<User> authenticate(String username, char[] password) {
    if (username == null || username.isBlank() || password == null) return Optional.empty();
    SchoolData data = store.load();
    User user = data.users().get(username.trim());
    if (user == null) return Optional.empty();
    boolean ok = PasswordHasher.verify(password, user.passwordSalt(), user.passwordHash());
    return ok ? Optional.of(user) : Optional.empty();
  }

  public List<User> listUsers(String query) {
    String q = query == null ? "" : query.trim().toLowerCase();
    return store.load().users().values().stream()
        .filter(u -> q.isEmpty() || u.username().toLowerCase().contains(q) || u.role().name().toLowerCase().contains(q))
        .sorted(Comparator.comparing(User::username, String.CASE_INSENSITIVE_ORDER))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public User createUser(String username, char[] password, Role role) {
    validateUsername(username);
    if (password == null || password.length < 4) {
      throw new ValidationException("Palavra-passe deve ter pelo menos 4 caracteres.");
    }
    SchoolData data = store.load();
    String u = username.trim();
    if (data.users().containsKey(u)) throw new ValidationException("Utilizador ja existe.");
    PasswordHasher.Hash hash = PasswordHasher.hash(password);
    User user = new User(u, hash.hashBase64(), hash.saltBase64(), role == null ? Role.STAFF : role);
    data.putUser(user);
    store.save();
    return user;
  }

  public User updateUserRole(String username, Role role) {
    validateUsername(username);
    if (role == null) throw new ValidationException("Role e obrigatorio.");
    SchoolData data = store.load();
    User existing = data.users().get(username.trim());
    if (existing == null) throw new ValidationException("Utilizador nao encontrado.");
    User updated = new User(existing.username(), existing.passwordHash(), existing.passwordSalt(), role);
    data.putUser(updated);
    store.save();
    return updated;
  }

  public User resetPassword(String username, char[] newPassword) {
    validateUsername(username);
    if (newPassword == null || newPassword.length < 4) {
      throw new ValidationException("Palavra-passe deve ter pelo menos 4 caracteres.");
    }
    SchoolData data = store.load();
    User existing = data.users().get(username.trim());
    if (existing == null) throw new ValidationException("Utilizador nao encontrado.");
    PasswordHasher.Hash hash = PasswordHasher.hash(newPassword);
    User updated = new User(existing.username(), hash.hashBase64(), hash.saltBase64(), existing.role());
    data.putUser(updated);
    store.save();
    return updated;
  }

  public void deleteUser(String username) {
    validateUsername(username);
    String u = username.trim();
    if ("admin".equalsIgnoreCase(u)) throw new ValidationException("Nao e permitido apagar o utilizador admin.");
    SchoolData data = store.load();
    data.users().remove(u);
    store.save();
  }

  private static void validateUsername(String username) {
    if (username == null || username.isBlank()) throw new ValidationException("Utilizador e obrigatorio.");
    String u = username.trim();
    if (u.length() < 3) throw new ValidationException("Utilizador deve ter pelo menos 3 caracteres.");
    if (!u.matches("[A-Za-z0-9._-]+")) throw new ValidationException("Utilizador contem caracteres invalidos.");
  }
}
