package com.novapasta.school.ui.paint;

import javax.swing.*;
import java.awt.*;

/**
 * Painel com pintura de fundo em gradiente.
 *
 * <p>Usado como base para fundos modernos (ex.: app e sidebar).</p>
 */
public final class GradientPanel extends JPanel {
  private final Color c1;
  private final Color c2;

  public GradientPanel(Color c1, Color c2) {
    this.c1 = c1;
    this.c2 = c2;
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
      g2.fillRect(0, 0, w, h);
    } finally {
      g2.dispose();
    }
    super.paintComponent(g);
  }
}
