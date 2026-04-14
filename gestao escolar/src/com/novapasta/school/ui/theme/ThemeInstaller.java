package com.novapasta.school.ui.theme;

import javax.swing.*;
import java.awt.*;

/**
 * Instala Look & Feel + defaults de UI para a aplicação Swing.
 *
 * <p>Chamado no arranque em {@link com.novapasta.school.App} antes de criar componentes.</p>
 */
public final class ThemeInstaller {
  private ThemeInstaller() {}

  public static void installVibrant() {
    try {
      for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
        if ("Nimbus".equals(info.getName())) {
          UIManager.setLookAndFeel(info.getClassName());
          break;
        }
      }
    } catch (Exception ignored) {
    }

    Font base = new Font("Segoe UI", Font.PLAIN, 13);
    UIManager.put("defaultFont", base);

    UIManager.put("control", Palette.appBackground());
    UIManager.put("info", Palette.appBackground());
    UIManager.put("nimbusBase", Palette.accent());
    UIManager.put("nimbusBlueGrey", new Color(214, 222, 242));
    UIManager.put("nimbusLightBackground", Palette.surface());
    UIManager.put(
        "nimbusFocus",
        new Color(Palette.accent().getRed(), Palette.accent().getGreen(), Palette.accent().getBlue(), 110));
    UIManager.put("text", Palette.textStrong());

    UIManager.put("Table.alternateRowColor", new Color(248, 250, 255));
    UIManager.put("Table.gridColor", Palette.border());
    UIManager.put("Table.showGrid", Boolean.FALSE);
    UIManager.put("Table.intercellSpacing", new Dimension(0, 0));

    UIManager.put("ScrollBar.thumb", new Color(180, 190, 210));
    UIManager.put("ScrollBar.thumbDarkShadow", new Color(180, 190, 210));
    UIManager.put("ScrollBar.thumbHighlight", new Color(200, 210, 230));

    UIManager.put("TextField.background", Color.WHITE);
    UIManager.put("PasswordField.background", Color.WHITE);
    UIManager.put("TextField.border", BorderFactory.createLineBorder(Palette.border(), 1, true));
    UIManager.put("PasswordField.border", BorderFactory.createLineBorder(Palette.border(), 1, true));
  }
}
