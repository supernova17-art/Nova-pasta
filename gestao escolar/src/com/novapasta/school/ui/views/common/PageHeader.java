package com.novapasta.school.ui.views.common;

import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.paint.RoundedPanel;

import javax.swing.*;
import java.awt.*;

/**
 * Builder de cabeçalho padrão para páginas (título + subtítulo + área de ações).
 *
 * <p>A área de ações é um {@link javax.swing.JPanel} com nome {@code pageHeaderActions}.</p>
 */
public final class PageHeader {
  private PageHeader() {}

  public static JPanel build(String title, String subtitle) {
    JLabel h1 = new JLabel(title);
    h1.setFont(h1.getFont().deriveFont(Font.BOLD, 22f));
    JLabel sub = new JLabel(subtitle);
    sub.setForeground(Palette.textMuted());

    JPanel titles = new JPanel();
    titles.setOpaque(false);
    titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
    titles.add(h1);
    titles.add(Box.createVerticalStrut(4));
    titles.add(sub);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    actions.setOpaque(false);
    actions.setName("pageHeaderActions");

    RoundedPanel card = new RoundedPanel(18, Palette.surface(), Palette.border());
    card.setLayout(new BorderLayout());
    card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    card.add(titles, BorderLayout.WEST);
    card.add(actions, BorderLayout.EAST);

    JPanel wrap = new JPanel(new BorderLayout());
    wrap.setOpaque(false);
    wrap.setBorder(BorderFactory.createEmptyBorder(18, 18, 0, 18));
    wrap.add(card, BorderLayout.CENTER);
    return wrap;
  }
}
