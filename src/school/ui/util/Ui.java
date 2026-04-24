package school.ui.util;

import school.service.ValidationException;

import javax.swing.*;
import java.awt.*;

/**
 * UtilitÃ¡rios de UI para mensagens e execuÃ§Ã£o protegida.
 *
 * <p>{@link #runGuarded} converte erros comuns (validaÃ§Ã£o, nÃºmero invÃ¡lido, exceÃ§Ãµes) em diÃ¡logos.</p>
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

