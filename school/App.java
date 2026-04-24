package school;

import school.persistence.SchoolDataStore;
import school.service.AuthService;
import school.service.SchoolService;
import school.ui.AppFrame;
import school.ui.LoginDialog;
import school.ui.theme.ThemeInstaller;

import javax.swing.*;
import java.nio.file.Path;

/**
 * Ponto de entrada da aplicaÃ§Ã£o (desktop Java Swing).
 *
 * <p>Responsabilidades principais:
 *
 * <ul>
 *   <li>Instalar o tema ({@link school.ui.theme.ThemeInstaller});
 *   <li>Inicializar a camada de dados/serviÃ§os;
 *   <li>Mostrar o login e, se autenticado, abrir a janela principal ({@link school.ui.AppFrame}).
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

