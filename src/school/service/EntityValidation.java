package school.service;

/**
 * Regras de validacao reutilizadas pelos servicos de dominio.
 *
 * <p>Esta classe existe para evitar duplicacao e manter as validacoes
 * consistentes em toda a aplicacao.</p>
 */
final class EntityValidation {
  private EntityValidation() {}

  static void validateRequired(String value, String field) {
    if (value == null || value.isBlank()) {
      throw new ValidationException(field + " e obrigatorio.");
    }
  }

  static void validateEmail(String email) {
    if (email == null || email.isBlank()) return;
    String normalized = email.trim();
    if (!normalized.contains("@") || normalized.startsWith("@") || normalized.endsWith("@")) {
      throw new ValidationException("Email invalido.");
    }
  }

  static String safeTrim(String value) {
    return value == null ? "" : value.trim();
  }
}

