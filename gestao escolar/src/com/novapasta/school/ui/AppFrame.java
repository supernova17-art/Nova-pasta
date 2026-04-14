package com.novapasta.school.ui;

import com.novapasta.school.model.Role;
import com.novapasta.school.model.User;
import com.novapasta.school.service.AuthService;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.Sidebar;
import com.novapasta.school.ui.components.TopBar;
import com.novapasta.school.ui.paint.GradientPanel;
import com.novapasta.school.ui.responsive.Breakpoint;
import com.novapasta.school.ui.responsive.Responsive;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.views.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Janela principal da aplicação.
 *
 * <p>Orquestra navegação entre "views" (CardLayout), sidebar/topbar e aplica layouts responsivos
 * com base em {@link com.novapasta.school.ui.responsive.Breakpoint}.</p>
 */
public final class AppFrame extends JFrame {
  private final SchoolService schoolService;
  private final AuthService authService;

  private final JPanel content = new JPanel(new CardLayout());
  private final Sidebar sidebar;
  private final TopBar topBar;
  private final List<Responsive> responsiveChildren = new ArrayList<>();

  private Breakpoint breakpoint = Breakpoint.REGULAR;
  private User user;

  public AppFrame(SchoolService schoolService, AuthService authService, User user) {
    super("NovaPasta School Manager");
    this.schoolService = schoolService;
    this.authService = authService;
    this.user = user;

    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(860, 640));

    DashboardView dashboard = new DashboardView(schoolService);
    StudentsView students = new StudentsView(schoolService);
    TeachersView teachers = new TeachersView(schoolService);
    CoursesView courses = new CoursesView(schoolService);
    EnrollmentsView enrollments = new EnrollmentsView(schoolService);
    UsersView users = new UsersView(authService);

    registerResponsive(dashboard, students, teachers, courses, enrollments, users);

    content.setOpaque(false);
    content.add(dashboard, Routes.DASHBOARD);
    content.add(students, Routes.STUDENTS);
    content.add(teachers, Routes.TEACHERS);
    content.add(courses, Routes.COURSES);
    content.add(enrollments, Routes.ENROLLMENTS);
    if (user.role() == Role.ADMIN) {
      content.add(users, Routes.USERS);
    }

    sidebar = new Sidebar(user, this::showRoute, this::toggleSidebarCompact, Routes.DASHBOARD);
    topBar = new TopBar(user, this::toggleSidebarCompact, this::logout);

    GradientPanel root = new GradientPanel(Palette.appBackground2(), Palette.appBackground());
    root.setLayout(new BorderLayout());
    root.add(sidebar, BorderLayout.WEST);

    JPanel right = new JPanel(new BorderLayout());
    right.setOpaque(false);
    right.add(topBar, BorderLayout.NORTH);
    right.add(content, BorderLayout.CENTER);
    root.add(right, BorderLayout.CENTER);

    setContentPane(root);

    addComponentListener(
        new ComponentAdapter() {
          @Override
          public void componentResized(ComponentEvent e) {
            applyBreakpoint(getWidth());
          }
        });

    pack();
    setLocationRelativeTo(null);
    showRoute(Routes.DASHBOARD);
    applyBreakpoint(getWidth());
  }

  private void logout() {
    int res =
        JOptionPane.showConfirmDialog(
            this,
            "Terminar sessao?",
            "Sair",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
    if (res != JOptionPane.YES_OPTION) return;
    LoginDialog login = new LoginDialog(this, authService);
    login.setVisible(true);
    if (!login.isAuthenticated()) {
      System.exit(0);
      return;
    }
    this.user = login.getAuthenticatedUser();
    topBar.setUser(this.user);
    // Sidebar items depend on role; simplest is restart.
    System.exit(0);
  }

  private void showRoute(String route) {
    CardLayout cl = (CardLayout) content.getLayout();
    cl.show(content, route);
    sidebar.setActiveRoute(route);
  }

  private void toggleSidebarCompact() {
    sidebar.setCompact(!sidebar.isCompact());
    revalidate();
    repaint();
  }

  private void applyBreakpoint(int width) {
    Breakpoint next = Breakpoint.fromWidth(width);
    if (next == breakpoint) return;
    breakpoint = next;
    boolean compact = breakpoint == Breakpoint.COMPACT;
    sidebar.setCompact(compact);
    topBar.setCompact(compact);
    for (Responsive child : responsiveChildren) {
      child.onBreakpoint(breakpoint);
    }
  }

  private void registerResponsive(Responsive... views) {
    for (Responsive v : views) {
      if (v != null) responsiveChildren.add(v);
    }
  }
}
