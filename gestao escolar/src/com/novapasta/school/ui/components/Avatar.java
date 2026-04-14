package com.novapasta.school.ui.components;

import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import java.awt.*;

/**
 * Componente que desenha um avatar (texto/iniciais) num círculo.
 *
 * <p>Usado em barras/menus para dar contexto visual ao utilizador.</p>
 */
public final class Avatar extends JComponent {
  private final String initials;
  private final int size;

  public Avatar(String fullName, int size) {
    this.initials = toInitials(fullName);
    this.size = size;
    setPreferredSize(new Dimension(size, size));
    setMinimumSize(new Dimension(size, size));
    setMaximumSize(new Dimension(size, size));
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    try {
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      int w = getWidth();
      int h = getHeight();
      int d = Math.min(w, h);
      int x = (w - d) / 2;
      int y = (h - d) / 2;

      GradientPaint gp = new GradientPaint(x, y, Palette.accent(), x + d, y + d, Palette.accent2());
      g2.setPaint(gp);
      g2.fillOval(x, y, d, d);

      g2.setColor(new Color(0, 0, 0, 30));
      g2.drawOval(x, y, d - 1, d - 1);

      g2.setColor(Color.WHITE);
      Font f = getFont().deriveFont(Font.BOLD, Math.max(14f, d * 0.36f));
      g2.setFont(f);
      FontMetrics fm = g2.getFontMetrics();
      int tw = fm.stringWidth(initials);
      int th = fm.getAscent();
      g2.drawString(initials, x + (d - tw) / 2, y + (d + th) / 2 - 2);
    } finally {
      g2.dispose();
    }
  }

  private static String toInitials(String name) {
    if (name == null) return "??";
    String[] parts = name.trim().split("\\s+");
    if (parts.length == 0 || parts[0].isBlank()) return "??";
    String a = parts[0].substring(0, 1).toUpperCase();
    String b = parts.length > 1 ? parts[parts.length - 1].substring(0, 1).toUpperCase() : a;
    return (a + b).toUpperCase();
  }
}
