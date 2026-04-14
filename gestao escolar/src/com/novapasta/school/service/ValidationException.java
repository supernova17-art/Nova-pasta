package com.novapasta.school.service;

/**
 * Exceção de validação (camada de serviço).
 *
 * <p>É capturada pela UI (ex.: {@code Ui.runGuarded}) para mostrar mensagens amigáveis ao utilizador.</p>
 */
public final class ValidationException extends RuntimeException {
  public ValidationException(String message) {
    super(message);
  }
}
