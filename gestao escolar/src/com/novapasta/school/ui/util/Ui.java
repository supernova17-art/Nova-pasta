package com.novapasta.school.ui.util;

import com.novapasta.school.service.ValidationException;

import javax.swing.*;
import java.awt.*;

/**
 * Utilitários de UI para mensagens e execução protegida.
 *
 * <p>{@link #runGuarded} converte erros comuns (validação, número inválido, exceções) em diálogos.</p>
 */
public final class Ui {
  private Ui() {}

  public static void showError(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Erro", JOptionPane.ERROR_MESSAGE);
  }

  public static void showInfo(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Info", JOptionPane.INFORMATION_MESSAGE);
  }

  public static void runGuarded(Component parent, Runnable r) {
    try {
      r.run();
    } catch (ValidationException ve) {
      showError(parent, ve.getMessage());
    } catch (NumberFormatException nfe) {
      showError(parent, "Numero invalido.");
    } catch (Exception ex) {
      showError(parent, "Ocorreu um erro inesperado.");
      ex.printStackTrace();
    }
  }
}
