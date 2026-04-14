package com.novapasta.school.ui.views;

import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.ResponsiveGridPanel;
import com.novapasta.school.ui.components.StatCard;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.responsive.Breakpoint;
import com.novapasta.school.ui.responsive.Responsive;
import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import java.awt.*;

/**
 * Página inicial com métricas rápidas.
 *
 * <p>Mostra contadores e refresca via {@link com.novapasta.school.service.SchoolService}.</p>
 */
public final class DashboardView extends JPanel implements Responsive {
  private final SchoolService service;
  private final StatCard students = new StatCard("Alunos", Palette.accent());
  private final StatCard teachers = new StatCard("Professores", Palette.accent2());
  private final StatCard courses = new StatCard("Cursos", new Color(251, 146, 60));
  private final StatCard activeEnrollments =
      new StatCard("Matriculas ativas", new Color(236, 72, 153));

  private final ResponsiveGridPanel grid = new ResponsiveGridPanel(320, 14, 14);

  public DashboardView(SchoolService service) {
    this.service = service;
    setLayout(new BorderLayout());
    setOpaque(false);

    RoundedPanel hero = new RoundedPanel(18, Palette.surface(), Palette.border());
    hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
    hero.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    JLabel h1 = new JLabel("Dashboard");
    h1.setFont(h1.getFont().deriveFont(Font.BOLD, 22f));
    JLabel sub = new JLabel("Visao geral rapida do sistema");
    sub.setForeground(Palette.textMuted());

    hero.add(h1);
    hero.add(Box.createVerticalStrut(4));
    hero.add(sub);

    JPanel top = new JPanel(new BorderLayout());
    top.setOpaque(false);
    top.setBorder(BorderFactory.createEmptyBorder(18, 18, 0, 18));
    top.add(hero, BorderLayout.CENTER);

    JPanel body = new JPanel(new BorderLayout());
    body.setOpaque(false);
    body.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

    grid.add(students);
    grid.add(teachers);
    grid.add(courses);
    grid.add(activeEnrollments);
    body.add(grid, BorderLayout.NORTH);

    add(top, BorderLayout.NORTH);
    add(body, BorderLayout.CENTER);

    refresh();
  }

  public void refresh() {
    students.setValue(service.countStudents());
    teachers.setValue(service.countTeachers());
    courses.setValue(service.countCourses());
    activeEnrollments.setValue(service.countActiveEnrollments());
  }

  @Override
  public void onBreakpoint(Breakpoint breakpoint) {}
}
