package com.novapasta.school.ui.components;

import com.novapasta.school.model.Role;
import com.novapasta.school.model.User;
import com.novapasta.school.ui.Routes;
import com.novapasta.school.ui.paint.GradientPanel;
import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Menu lateral (sidebar) com navegação entre páginas.
 *
 * <p>O conteúdo varia conforme {@link com.novapasta.school.model.Role} (ex.: admin vê Utilizadores).</p>
 */
public final class Sidebar extends JPanel {
  private static final int WIDE = 250;
  private static final int COMPACT = 78;

  private final Consumer<String> onRoute;
  private final Runnable onToggleCompact;
  private final Map<String, NavButton> buttons = new LinkedHashMap<>();

  private boolean compact;
  private String activeRoute;
  private final JLabel brand;
  private final JLabel tag;
  private final JButton toggle;
  private final JScrollPane navScroll;

  public Sidebar(User user, Consumer<String> onRoute, Runnable onToggleCompact, String initialRoute) {
    this.onRoute = Objects.requireNonNull(onRoute);
    this.onToggleCompact = Objects.requireNonNull(onToggleCompact);
    this.activeRoute = initialRoute;

    setLayout(new BorderLayout());

    GradientPanel top = new GradientPanel(Palette.sidebarBg2(), Palette.sidebarBg1());
    top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
    top.setBorder(BorderFactory.createEmptyBorder(16, 14, 10, 14));

    brand = new JLabel("NP");
    brand.setForeground(Color.WHITE);
    brand.setFont(brand.getFont().deriveFont(Font.BOLD, 18f));
    top.add(brand);
    top.add(Box.createVerticalStrut(10));

    tag = new JLabel("School Manager");
    tag.setForeground(new Color(255, 255, 255, 180));
    top.add(tag);

    JPanel navWrap = new JPanel(new BorderLayout());
    navWrap.setBackground(Palette.sidebarBg1());
    JPanel nav = new JPanel();
    nav.setOpaque(false);
    nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
    nav.setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));

    addNav(nav, Routes.DASHBOARD, "Dashboard");
    addNav(nav, Routes.STUDENTS, "Alunos");
    addNav(nav, Routes.TEACHERS, "Professores");
    addNav(nav, Routes.COURSES, "Cursos");
    addNav(nav, Routes.ENROLLMENTS, "Matriculas");
    if (user.role() == Role.ADMIN) {
      addNav(nav, Routes.USERS, "Utilizadores");
    }

    navScroll = new JScrollPane(nav);
    navScroll.setBorder(BorderFactory.createEmptyBorder());
    navScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    navScroll.getViewport().setOpaque(false);
    navScroll.setOpaque(false);
    navWrap.add(navScroll, BorderLayout.CENTER);

    JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    bottom.setOpaque(false);
    toggle = new ModernButton("Menu", ModernButton.Variant.GHOST, ModernButton.Tone.DARK);
    toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    toggle.addActionListener(e -> onToggleCompact.run());
    bottom.add(toggle);

    JPanel bottomWrap = new JPanel(new BorderLayout());
    bottomWrap.setBackground(Palette.sidebarBg1());
    bottomWrap.add(bottom, BorderLayout.WEST);

    add(top, BorderLayout.NORTH);
    add(navWrap, BorderLayout.CENTER);
    add(bottomWrap, BorderLayout.SOUTH);

    setCompact(false);
    setActiveRoute(initialRoute);
  }

  private void addNav(JPanel nav, String route, String label) {
    NavButton btn = new NavButton(label);
    btn.addActionListener(e -> onRoute.accept(route));
    buttons.put(route, btn);
    nav.add(btn);
    nav.add(Box.createVerticalStrut(8));
  }

  public boolean isCompact() {
    return compact;
  }

  public void setCompact(boolean compact) {
    this.compact = compact;
    int w = compact ? COMPACT : WIDE;
    setPreferredSize(new Dimension(w, 10));
    for (NavButton b : buttons.values()) {
      b.setCompact(compact);
    }
    tag.setVisible(!compact);
    brand.setFont(brand.getFont().deriveFont(Font.BOLD, compact ? 16f : 18f));
    toggle.setText("Menu");
    revalidate();
    repaint();
  }

  public void setActiveRoute(String route) {
    this.activeRoute = route;
    for (Map.Entry<String, NavButton> e : buttons.entrySet()) {
      e.getValue().setActive(e.getKey().equals(activeRoute));
    }
  }
}
