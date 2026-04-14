package com.novapasta.school.ui.paint;

import javax.swing.*;
import java.awt.*;

/**
 * Painel com gradiente e cantos arredondados.
 *
 * <p>Evita que um gradiente "vaze" para fora dos cantos arredondados do card.</p>
 */
public final class RoundedGradientPanel extends JPanel {
  private final int radius;
  private final Color c1;
  private final Color c2;
  private final Color border;

  public RoundedGradientPanel(int radius, Color c1, Color c2, Color border) {
    this.radius = radius;
    this.c1 = c1;
    this.c2 = c2;
    this.border = border;
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    try {
      g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = getWidth();
      int h = getHeight();
      if (w <= 0 || h <= 0) return;
      GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
      g2.setPaint(gp);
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

