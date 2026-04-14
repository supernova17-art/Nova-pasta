package com.novapasta.school.ui.components;

import com.novapasta.school.model.User;
import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/**
 * Barra superior com avatar/nome e ações (ex.: logout/compactar menu).
 *
 * <p>Também reage ao modo compacto para melhorar a legibilidade.</p>
 */
public final class TopBar extends JPanel {
  private final JLabel who = new JLabel();
  private final JButton menu = new ModernButton("Menu", ModernButton.Variant.SECONDARY);
  private boolean compact;
  private User user;

  public TopBar(User user, Runnable onToggleSidebar, Runnable onLogout) {
    setLayout(new BorderLayout());
    setBackground(Palette.surface());
    setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Palette.border()));

    menu.setFocusPainted(false);
    menu.addActionListener(e -> onToggleSidebar.run());

    who.setForeground(Palette.textMuted());
    setUser(user);

    JButton logout = new ModernButton("Sair", ModernButton.Variant.GHOST);
    logout.addActionListener(e -> onLogout.run());

    JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    left.setOpaque(false);
    left.add(menu);

    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    right.setOpaque(false);
    right.add(who);
    right.add(logout);

    add(left, BorderLayout.WEST);
    add(right, BorderLayout.EAST);
  }

  public void setUser(User user) {
    this.user = Objects.requireNonNull(user);
    updateWho();
  }

  public void setCompact(boolean compact) {
    this.compact = compact;
    menu.setText("Menu");
    updateWho();
  }

  private void updateWho() {
    if (user == null) return;
    who.setText(
        compact ? (user.username() + " (" + user.role() + ")") : ("Sessao: " + user.username() + " (" + user.role() + ")"));
  }
}
