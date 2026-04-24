package school.service;

/**
 * ExceÃ§Ã£o de validaÃ§Ã£o (camada de serviÃ§o).
 *
 * <p>Ã‰ capturada pela UI (ex.: {@code Ui.runGuarded}) para mostrar mensagens amigÃ¡veis ao utilizador.</p>
 */
public final class ValidationException extends RuntimeException {
  public ValidationException(String message) {
    super(message);
  }
}

