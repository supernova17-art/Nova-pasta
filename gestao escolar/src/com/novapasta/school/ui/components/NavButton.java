package com.novapasta.school.ui.components;

import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import java.awt.*;

/**
 * Botão de navegação da sidebar.
 *
 * <p>Suporta modo compacto e estado ativo/inativo.</p>
 */
public final class NavButton extends JButton {
  private boolean active;
  private boolean compact;
  private final String fullText;

  public NavButton(String text) {
    super(text);
    this.fullText = text;
    setHorizontalAlignment(SwingConstants.LEFT);
    setFocusPainted(false);
    setBorderPainted(false);
    setContentAreaFilled(true);
    setOpaque(true);
    setForeground(Color.WHITE);
    setBackground(new Color(30, 41, 59));
    setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

    setRolloverEnabled(true);
    getModel().addChangeListener(e -> updateStyle());
    updateStyle();
  }

  public void setActive(boolean active) {
    this.active = active;
    updateStyle();
  }

  public void setCompact(boolean compact) {
    this.compact = compact;
    setText(compact ? shortLabel(fullText) : fullText);
    setHorizontalAlignment(compact ? SwingConstants.CENTER : SwingConstants.LEFT);
    setBorder(
        compact
            ? BorderFactory.createEmptyBorder(12, 10, 12, 10)
            : BorderFactory.createEmptyBorder(10, 12, 10, 12));
    setMaximumSize(new Dimension(Integer.MAX_VALUE, compact ? 52 : 44));
    updateStyle();
  }

  private void updateStyle() {
    ButtonModel m = getModel();
    boolean hover = m.isRollover();
    if (active) {
      setBackground(Palette.accent());
      setForeground(Color.WHITE);
    } else if (m.isPressed()) {
      setBackground(new Color(15, 23, 42));
      setForeground(Color.WHITE);
    } else if (hover) {
      setBackground(new Color(51, 65, 85));
      setForeground(Color.WHITE);
    } else {
      setBackground(new Color(30, 41, 59));
      setForeground(Color.WHITE);
    }
    setToolTipText(compact ? fullText : null);
  }

  private static String shortLabel(String full) {
    if (full == null || full.isBlank()) return "?";
    String[] parts = full.trim().split("\\s+");
    if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
    String a = parts[0].substring(0, 1).toUpperCase();
    String b = parts[1].substring(0, 1).toUpperCase();
    return a + b;
  }
}
