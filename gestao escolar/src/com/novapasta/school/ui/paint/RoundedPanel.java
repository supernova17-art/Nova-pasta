package com.novapasta.school.ui.paint;

import javax.swing.*;
import java.awt.*;

/**
 * Painel com cantos arredondados (e opcionalmente borda).
 *
 * <p>É o "card" base da UI: superfícies, caixas e headers.</p>
 */
public class RoundedPanel extends JPanel {
  private final int radius;
  private final Color fill;
  private final Color border;

  public RoundedPanel(int radius, Color fill, Color border) {
    this.radius = radius;
    this.fill = fill;
    this.border = border;
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    try {
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = getWidth();
      int h = getHeight();
      if (w <= 0 || h <= 0) return;
      g2.setColor(fill);
      g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
      if (border != null) {
        g2.setColor(border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
      }
    } finally {
      g2.dispose();
    }
    super.paintComponent(g);
  }
}
