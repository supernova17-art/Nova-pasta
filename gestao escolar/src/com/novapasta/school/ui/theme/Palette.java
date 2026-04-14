package com.novapasta.school.ui.theme;

import java.awt.*;

/**
 * Paleta central de cores da aplicação.
 *
 * <p>Evita cores "hard-coded" espalhadas e facilita ajustes de tema.</p>
 */
public final class Palette {
  private Palette() {}

  public static Color appBackground() {
    return new Color(238, 242, 255);
  }

  public static Color appBackground2() {
    return new Color(246, 248, 255);
  }

  public static Color surface() {
    return new Color(255, 255, 255);
  }

  public static Color surface2() {
    return new Color(250, 252, 255);
  }

  public static Color border() {
    return new Color(220, 226, 242);
  }

  public static Color textMuted() {
    return new Color(84, 94, 122);
  }

  public static Color textStrong() {
    return new Color(16, 24, 40);
  }

  public static Color accent() {
    return new Color(88, 101, 242);
  }

  public static Color accent2() {
    return new Color(20, 184, 166);
  }

  public static Color danger() {
    return new Color(239, 68, 68);
  }

  public static Color sidebarBg1() {
    return new Color(17, 24, 39);
  }

  public static Color sidebarBg2() {
    return new Color(55, 48, 163);
  }
}
