package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.model.Student;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.service.report.StudentReport;
import com.novapasta.school.service.report.StudentReportRow;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.components.Avatar;
import com.novapasta.school.ui.components.StatCard;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.views.tables.StudentGradesTableModel;
import com.novapasta.school.ui.views.dialogs.StudentResultsDialog;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Diálogo de perfil do aluno.
 *
 * <p>Agrega informações: dados pessoais, matrículas, resultados e métricas.</p>
 */
public final class StudentProfileDialog extends JDialog {
  // Service layer used to fetch grades/reports and schedule information.
  private final SchoolService service;

  // Student whose data is being shown in this dialog.
  private final Student student;

  // Table model that shows one row per discipline (course) with grade/status.
  private final StudentGradesTableModel gradesModel;

  // Labels used in the "Notas" panel header (quick summary).
  private final JLabel avgLabel = new JLabel("Media: -");
  private final JLabel statsLabel = new JLabel(" ");

  // Stat cards shown above the grades table; they are also clickable for drill-down.
  private final StatCard avgCard = new StatCard("Media", Palette.accent());
  private final StatCard wavgCard = new StatCard("Media ponderada", Palette.accent2());
  private final StatCard gradedCard = new StatCard("Notas", new Color(120, 140, 255));
  private final StatCard passedCard = new StatCard("Aprovacoes", new Color(70, 200, 120));
  private final StatCard failedCard = new StatCard("Reprovacoes", new Color(220, 53, 69));
  private final StatCard totalCard = new StatCard("Disciplinas", new Color(255, 64, 129));

  // Cached report used by card click handlers to show metric details.
  private StudentReport currentReport;

  // Left card: student information. Right card: grades and metrics.
  private final RoundedPanel profileCard = new RoundedPanel(22, Palette.surface(), Palette.border());
  private final RoundedPanel notesCard = new RoundedPanel(22, Palette.surface(), Palette.border());

  // Split view that keeps profile and grades side-by-side.
  private final JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);

  public StudentProfileDialog(Window owner, SchoolService service, Student student) {
    super(owner, "Perfil do Aluno", ModalityType.APPLICATION_MODAL);
    this.service = service;
    this.student = student;
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    // Model is filled by refreshGrades() and feeds the grades table.
    gradesModel = new StudentGradesTableModel(service);

    // Dialog footer actions (only close for now).
    JButton close = new ModernButton("Fechar", ModernButton.Variant.GHOST);
    close.addActionListener(e -> dispose());
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    actions.setOpaque(false);
    actions.add(close);

    // Left card content.
    profileCard.setLayout(new BorderLayout());
    profileCard.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    profileCard.add(profileBody(), BorderLayout.CENTER);

    // Right card content.
    notesCard.setLayout(new BorderLayout());
    notesCard.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    notesCard.add(notesBody(), BorderLayout.CENTER);

    // Split layout (profile | grades).
    split.setLeftComponent(profileCard);
    split.setRightComponent(notesCard);
    // Give more room to the grades table (right side) so columns are readable.
    split.setResizeWeight(0.28);
    split.setDividerSize(10);
    split.setOneTouchExpandable(true);
    split.setContinuousLayout(true);
    split.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    split.setOpaque(false);

    // Main container (split + footer).
    JPanel main = new JPanel(new BorderLayout());
    main.setOpaque(false);
    main.add(split, BorderLayout.CENTER);
    main.add(actions, BorderLayout.SOUTH);

    // Outer card to keep consistent rounded styling.
    RoundedPanel surface = new RoundedPanel(26, Palette.surface(), Palette.border());
    surface.setLayout(new BorderLayout());
    surface.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
    surface.add(main, BorderLayout.CENTER);

    // Root background.
    JPanel root = new JPanel(new GridBagLayout());
    root.setBackground(Palette.appBackground());
    root.add(surface);
    setContentPane(root);

    // Load grades/metrics once the UI is built.
    refreshGrades();

    // Wider dialog improves readability for the grades table.
    setMinimumSize(new Dimension(1040, 660));
    setSize(1240, 760);
    setLocationRelativeTo(owner);
  }

  private JComponent profileBody() {
    // Left side: student identification + basic fields + CTA (calendar button).
    JPanel root = new JPanel();
    root.setOpaque(false);
    root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

    JPanel hero = new JPanel(new BorderLayout(12, 0));
    hero.setOpaque(false);

    Avatar avatar = new Avatar(student.fullName(), 72);

    JPanel who = new JPanel();
    who.setOpaque(false);
    who.setLayout(new BoxLayout(who, BoxLayout.Y_AXIS));
    JLabel name = new JLabel(student.fullName());
    name.setFont(name.getFont().deriveFont(Font.BOLD, 20f));
    JLabel id = new JLabel("ID: " + student.id());
    id.setForeground(Palette.textMuted());
    who.add(name);
    who.add(Box.createVerticalStrut(4));
    who.add(id);

    hero.add(avatar, BorderLayout.WEST);
    hero.add(who, BorderLayout.CENTER);

    root.add(hero);
    root.add(Box.createVerticalStrut(14));

    JLabel aboutTitle = new JLabel("Perfil");
    aboutTitle.setFont(aboutTitle.getFont().deriveFont(Font.BOLD, 14f));
    root.add(aboutTitle);
    root.add(Box.createVerticalStrut(10));

    JPanel fields = new JPanel(new GridBagLayout());
    fields.setOpaque(false);
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.weightx = 1;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.insets = new Insets(0, 0, 10, 0);

    fields.add(kv("Email", student.email()), gc);
    gc.gridy++;
    fields.add(kv("Telefone", student.phone()), gc);
    gc.gridy++;
    String birth = student.birthDate() == null ? "-" : student.birthDate().toString();
    fields.add(kv("Nascimento", birth), gc);

    root.add(fields);

    // Call-to-actions related to the student: schedule + results.
    JButton schedule = new ModernButton("Calendario de aulas", ModernButton.Variant.PRIMARY);
    schedule.setAlignmentX(Component.LEFT_ALIGNMENT);
    schedule.addActionListener(
        e -> new StudentScheduleDialog(StudentProfileDialog.this, service, student).setVisible(true));

    JButton results = new ModernButton("Resultados", ModernButton.Variant.SECONDARY);
    results.setAlignmentX(Component.LEFT_ALIGNMENT);
    results.addActionListener(
        e -> new StudentResultsDialog(StudentProfileDialog.this, service, student).setVisible(true));

    JPanel ctas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    ctas.setOpaque(false);
    ctas.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
    ctas.add(schedule);
    ctas.add(results);
    root.add(ctas);

    JLabel tip = new JLabel("Dica: duplo clique no aluno abre este perfil.");
    tip.setForeground(Palette.textMuted());
    tip.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
    root.add(tip);

    return root;
  }

  private JComponent notesBody() {
    // Right side: summary metrics + table with grades per discipline.
    JPanel root = new JPanel(new BorderLayout(0, 10));
    root.setOpaque(false);

    JPanel head = new JPanel();
    head.setOpaque(false);
    head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));

    JLabel title = new JLabel("Notas por disciplina");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 14f));

    avgLabel.setForeground(Palette.textMuted());
    statsLabel.setForeground(Palette.textMuted());
    avgLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
    statsLabel.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));

    head.add(title);
    head.add(avgLabel);
    head.add(statsLabel);

    JPanel summary = new JPanel(new GridLayout(2, 3, 12, 12));
    summary.setOpaque(false);
    summary.add(avgCard);
    summary.add(wavgCard);
    summary.add(gradedCard);
    summary.add(passedCard);
    summary.add(failedCard);
    summary.add(totalCard);

    wireMetricClick(avgCard, StudentMetricDialog.Metric.AVERAGE);
    wireMetricClick(wavgCard, StudentMetricDialog.Metric.WEIGHTED_AVERAGE);
    wireMetricClick(gradedCard, StudentMetricDialog.Metric.GRADED);
    wireMetricClick(passedCard, StudentMetricDialog.Metric.PASSED);
    wireMetricClick(failedCard, StudentMetricDialog.Metric.FAILED);
    wireMetricClick(totalCard, StudentMetricDialog.Metric.ALL_DISCIPLINES);

    JTable table = new JTable(gradesModel);
    table.setRowHeight(30);
    table.setFillsViewportHeight(true);
    // Allow a wider table with horizontal scrolling (prevents column text from being squeezed).
    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setAutoCreateRowSorter(true);
    try {
      table.getColumnModel().getColumn(0).setPreferredWidth(560); // Disciplina
      table.getColumnModel().getColumn(1).setPreferredWidth(95);  // Carga
      table.getColumnModel().getColumn(2).setPreferredWidth(90);  // Nota
      table.getColumnModel().getColumn(3).setPreferredWidth(135); // Resultado
      table.getColumnModel().getColumn(4).setPreferredWidth(140); // Estado
      table.getColumnModel().getColumn(5).setPreferredWidth(140); // Data
    } catch (Exception ignored) {
    }

    JScrollPane scroll = new JScrollPane(table);
    scroll.setBorder(BorderFactory.createEmptyBorder());

    RoundedPanel surface = new RoundedPanel(18, Palette.surface2(), Palette.border());
    surface.setLayout(new BorderLayout());
    surface.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    surface.add(scroll, BorderLayout.CENTER);

    JPanel top = new JPanel();
    top.setOpaque(false);
    top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
    top.add(head);
    top.add(Box.createVerticalStrut(10));
    top.add(summary);

    root.add(top, BorderLayout.NORTH);
    root.add(surface, BorderLayout.CENTER);
    return root;
  }

  private void refreshGrades() {
    // Build the report from the service and update both the table and the stat cards.
    StudentReport report = service.buildStudentReport(student.id());
    currentReport = report;
    List<StudentReportRow> rows = report.rows();
    gradesModel.setRows(rows);

    if (report.average() == null) {
      avgLabel.setText("Media: -");
      avgCard.setValueText("-");
    } else {
      avgLabel.setText(String.format("Media: %.2f  (com %d notas)", report.average(), report.gradedCourses()));
      avgCard.setValueText(String.format("%.2f", report.average()));
    }

    if (report.weightedAverage() == null) {
      wavgCard.setValueText("-");
    } else {
      wavgCard.setValueText(String.format("%.2f", report.weightedAverage()));
    }

    gradedCard.setValue(report.gradedCourses());
    passedCard.setValue(report.passedCourses());
    int failed = Math.max(0, report.gradedCourses() - report.passedCourses());
    failedCard.setValue(failed);
    totalCard.setValue(report.totalCourses());

    statsLabel.setText(
        "Disciplinas: "
            + report.totalCourses()
            + "  Concluidas: "
            + report.completedCourses()
            + "  Notas: "
            + report.gradedCourses()
            + "  Aprovacoes: "
            + report.passedCourses()
            + "  Reprovacoes: "
            + failed);
  }

  private void wireMetricClick(StatCard card, StudentMetricDialog.Metric metric) {
    // Each card opens a small dialog with a filtered view of rows (e.g., only passed).
    card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    card.setToolTipText("Clique para ver detalhes");
    card.addMouseListener(
        new java.awt.event.MouseAdapter() {
          @Override
          public void mouseClicked(java.awt.event.MouseEvent e) {
            if (currentReport == null) return;
            StudentMetricDialog dlg =
                new StudentMetricDialog(
                    SwingUtilities.getWindowAncestor(StudentProfileDialog.this), currentReport, metric);
            dlg.setVisible(true);
          }
        });
  }

  private static JComponent kv(String k, String v) {
    // Small helper to render key/value blocks in the profile panel.
    JPanel p = new JPanel();
    p.setOpaque(false);
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    JLabel key = new JLabel(k);
    key.setForeground(Palette.textMuted());
    JLabel val = new JLabel(v == null || v.isBlank() ? "-" : v);
    val.setForeground(Palette.textStrong());
    p.add(key);
    p.add(Box.createVerticalStrut(4));
    p.add(val);
    return p;
  }

  // Side-by-side layout handled by JSplitPane.
}
