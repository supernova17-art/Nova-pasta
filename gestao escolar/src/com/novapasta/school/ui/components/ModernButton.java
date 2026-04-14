package com.novapasta.school.ui.components;

import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import java.awt.*;

/**
 * Botão com estilos/variantes consistentes (primary/secondary/ghost/danger).
 *
 * <p>Centraliza cores, bordas e estados para manter a UI coesa.</p>
 */
public final class ModernButton extends JButton {
  public enum Variant {
    PRIMARY,
    SECONDARY,
    DANGER,
    GHOST
  }

  public enum Tone {
    LIGHT,
    DARK
  }

  private Variant variant;
  private Tone tone;

  public ModernButton(String text, Variant variant) {
    this(text, variant, Tone.LIGHT);
  }

  public ModernButton(String text, Variant variant, Tone tone) {
    super(text);
    this.variant = variant == null ? Variant.SECONDARY : variant;
    this.tone = tone == null ? Tone.LIGHT : tone;

    setFocusPainted(false);
    setBorderPainted(false);
    setContentAreaFilled(false);
    setOpaque(false);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    setRolloverEnabled(true);
    setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

    getModel().addChangeListener(e -> updateColors());
    updateColors();
  }

  public void setVariant(Variant variant) {
    this.variant = variant == null ? Variant.SECONDARY : variant;
    updateColors();
    repaint();
  }

  public void setTone(Tone tone) {
    this.tone = tone == null ? Tone.LIGHT : tone;
    updateColors();
    repaint();
  }

  @Override
  public Dimension getPreferredSize() {
    Dimension d = super.getPreferredSize();
    int h = Math.max(36, d.height);
    return new Dimension(d.width, h);
  }

  @Override
  protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    try {
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

      int w = getWidth();
      int h = getHeight();
      if (w <= 0 || h <= 0) return;

      ButtonModel m = getModel();
      boolean pressed = m.isPressed();
      boolean hover = m.isRollover();
      boolean enabled = isEnabled();

      int arc = 14;
      Color bg = backgroundFor(enabled, hover, pressed);
      Color border = borderFor(enabled, hover, pressed);

      if (bg.getAlpha() > 0) {
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
      }
      if (border.getAlpha() > 0) {
        g2.setColor(border);
        g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
      }
    } finally {
      g2.dispose();
    }

    super.paintComponent(g);
  }

  private void updateColors() {
    setForeground(foregroundFor(isEnabled()));
  }

  private Color foregroundFor(boolean enabled) {
    if (!enabled) return new Color(120, 125, 140);
    return switch (variant) {
      case PRIMARY, DANGER -> Color.WHITE;
      case SECONDARY -> tone == Tone.DARK ? new Color(255, 255, 255, 230) : Palette.textStrong();
      case GHOST -> tone == Tone.DARK ? new Color(255, 255, 255, 230) : Palette.accent();
    };
  }

  private Color backgroundFor(boolean enabled, boolean hover, boolean pressed) {
    if (!enabled) {
      return switch (variant) {
        case PRIMARY, DANGER -> new Color(210, 214, 225);
        case SECONDARY -> new Color(245, 246, 250);
        case GHOST -> new Color(0, 0, 0, 0);
      };
    }

    return switch (variant) {
      case PRIMARY -> {
        Color base = Palette.accent();
        if (pressed) yield darker(base, 0.12f);
        if (hover) yield darker(base, 0.06f);
        yield base;
      }
      case DANGER -> {
        Color base = Palette.danger();
        if (pressed) yield darker(base, 0.12f);
        if (hover) yield darker(base, 0.06f);
        yield base;
      }
      case SECONDARY -> {
        if (tone == Tone.DARK) {
          if (pressed) yield new Color(255, 255, 255, 28);
          if (hover) yield new Color(255, 255, 255, 20);
          yield new Color(255, 255, 255, 12);
        }
        if (pressed) yield new Color(235, 238, 246);
        if (hover) yield new Color(246, 248, 255);
        yield Color.WHITE;
      }
      case GHOST -> {
        if (tone == Tone.DARK) {
          if (pressed) yield new Color(255, 255, 255, 26);
          if (hover) yield new Color(255, 255, 255, 18);
          yield new Color(0, 0, 0, 0);
        }
        Color a = Palette.accent();
        if (pressed) yield new Color(a.getRed(), a.getGreen(), a.getBlue(), 26);
        if (hover) yield new Color(a.getRed(), a.getGreen(), a.getBlue(), 18);
        yield new Color(0, 0, 0, 0);
      }
    };
  }

  private Color borderFor(boolean enabled, boolean hover, boolean pressed) {
    if (variant == Variant.GHOST) {
      if (tone == Tone.DARK) {
        if (!enabled) return new Color(255, 255, 255, 40);
        if (pressed) return new Color(255, 255, 255, 120);
        if (hover) return new Color(255, 255, 255, 90);
        return new Color(255, 255, 255, 70);
      }
      Color a = Palette.accent();
      if (!enabled) return new Color(a.getRed(), a.getGreen(), a.getBlue(), 60);
      if (pressed) return new Color(a.getRed(), a.getGreen(), a.getBlue(), 160);
      if (hover) return new Color(a.getRed(), a.getGreen(), a.getBlue(), 120);
      return new Color(a.getRed(), a.getGreen(), a.getBlue(), 90);
    }

    if (!enabled) return new Color(210, 214, 225);
    if (variant == Variant.SECONDARY) {
      if (tone == Tone.DARK) {
        if (pressed) return new Color(255, 255, 255, 120);
        if (hover) return new Color(255, 255, 255, 90);
        return new Color(255, 255, 255, 70);
      }
      if (pressed) return new Color(205, 212, 230);
      if (hover) return new Color(196, 205, 228);
      return Palette.border();
    }

    // PRIMARY / DANGER: subtle border
    if (pressed) return new Color(0, 0, 0, 50);
    if (hover) return new Color(0, 0, 0, 40);
    return new Color(0, 0, 0, 32);
  }

  private static Color darker(Color c, float amount) {
    float a = Math.max(0f, Math.min(1f, amount));
    int r = clamp((int) (c.getRed() * (1f - a)));
    int g = clamp((int) (c.getGreen() * (1f - a)));
    int b = clamp((int) (c.getBlue() * (1f - a)));
    return new Color(r, g, b);
  }

  private static int clamp(int v) {
    return Math.max(0, Math.min(255, v));
  }
}
