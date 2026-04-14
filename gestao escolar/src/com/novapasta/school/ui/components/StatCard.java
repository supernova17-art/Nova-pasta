package com.novapasta.school.ui.components;

import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import java.awt.*;

/**
 * Cartão de estatística (título + valor), com cor de destaque.
 *
 * <p>Usado no dashboard para contadores rápidos.</p>
 */
public final class StatCard extends RoundedPanel {
  private final JLabel value = new JLabel("0");

  public StatCard(String label, Color accent) {
    super(18, Palette.surface(), Palette.border());
    setLayout(new BorderLayout(10, 8));
    setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

    JLabel title = new JLabel(label);
    title.setForeground(Palette.textMuted());

    value.setFont(value.getFont().deriveFont(Font.BOLD, 26f));
    value.setForeground(Palette.textStrong());

    JPanel dot = new JPanel();
    dot.setOpaque(true);
    dot.setBackground(accent);
    dot.setPreferredSize(new Dimension(10, 10));
    dot.setMaximumSize(new Dimension(10, 10));

    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    top.setOpaque(false);
    top.add(dot);
    top.add(title);

    add(top, BorderLayout.NORTH);
    add(value, BorderLayout.CENTER);
  }

  public void setValue(int v) {
    setValueText(Integer.toString(v));
  }

  public void setValueText(String v) {
    value.setText(v == null || v.isBlank() ? "-" : v);
  }
}
