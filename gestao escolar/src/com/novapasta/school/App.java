package com.novapasta.school;

import com.novapasta.school.persistence.SchoolDataStore;
import com.novapasta.school.service.AuthService;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.AppFrame;
import com.novapasta.school.ui.LoginDialog;
import com.novapasta.school.ui.theme.ThemeInstaller;

import javax.swing.*;
import java.nio.file.Path;

/**
 * Ponto de entrada da aplicação (desktop Java Swing).
 *
 * <p>Responsabilidades principais:
 *
 * <ul>
 *   <li>Instalar o tema ({@link com.novapasta.school.ui.theme.ThemeInstaller});
 *   <li>Inicializar a camada de dados/serviços;
 *   <li>Mostrar o login e, se autenticado, abrir a janela principal ({@link com.novapasta.school.ui.AppFrame}).
 * </ul>
 */
public final class App {
  private App() {}

  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          ThemeInstaller.installVibrant();

          Path dataFile = Path.of("data", "school.dat");
          SchoolDataStore dataStore = new SchoolDataStore(dataFile);
          SchoolService schoolService = new SchoolService(dataStore);
          AuthService authService = new AuthService(dataStore);

          LoginDialog login = new LoginDialog(null, authService);
          login.setVisible(true);
          if (!login.isAuthenticated()) {
            System.exit(0);
            return;
          }

          AppFrame frame = new AppFrame(schoolService, authService, login.getAuthenticatedUser());
          frame.setVisible(true);
        });
  }
}
