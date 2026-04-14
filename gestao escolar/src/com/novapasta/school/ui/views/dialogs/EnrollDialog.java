package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.model.Course;
import com.novapasta.school.model.Student;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Diálogo para criar uma matrícula (inscrever aluno num curso) e definir estado/nota inicial. */
public final class EnrollDialog extends JDialog {
  private final SchoolService service;
  private final JComboBox<Student> students = new JComboBox<>();
  private final JComboBox<Course> courses = new JComboBox<>();
  private boolean saved;

  public EnrollDialog(Window owner, SchoolService service) {
    super(owner, "Matricular aluno", ModalityType.APPLICATION_MODAL);
    this.service = service;
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    List<Student> ss = service.listStudents("");
    for (Student s : ss) students.addItem(s);
    students.setRenderer(
        new DefaultListCellRenderer() {
          @Override
          public Component getListCellRendererComponent(
              JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Student s1) setText(s1.fullName() + " (" + s1.id() + ")");
            return this;
          }
        });

    List<Course> cs = service.listCourses("");
    for (Course c : cs) courses.addItem(c);
    courses.setRenderer(
        new DefaultListCellRenderer() {
          @Override
          public Component getListCellRendererComponent(
              JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Course c1) setText(c1.name() + " (" + c1.id() + ")");
            return this;
          }
        });

    JPanel form = new JPanel(new GridBagLayout());
    form.setOpaque(false);
    form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.weightx = 1;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.insets = new Insets(0, 0, 10, 0);

    form.add(row("Aluno", students), gc);
    gc.gridy++;
    form.add(row("Curso", courses), gc);

    JButton save = new ModernButton("Matricular", ModernButton.Variant.PRIMARY);
    save.addActionListener(e -> Ui.runGuarded(this, this::onSave));

    JButton cancel = new ModernButton("Cancelar", ModernButton.Variant.GHOST);
    cancel.addActionListener(e -> dispose());

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    actions.setOpaque(false);
    actions.add(cancel);
    actions.add(save);

    RoundedPanel surface = new RoundedPanel(22, Palette.surface(), Palette.border());
    surface.setLayout(new BorderLayout());
    surface.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
    surface.add(form, BorderLayout.CENTER);
    surface.add(actions, BorderLayout.SOUTH);

    JPanel root = new JPanel(new GridBagLayout());
    root.setBackground(Palette.appBackground());
    root.add(surface);
    setContentPane(root);

    getRootPane().setDefaultButton(save);
    setSize(580, 330);
    setLocationRelativeTo(owner);
  }

  public boolean isSaved() {
    return saved;
  }

  private void onSave() {
    Student s = (Student) students.getSelectedItem();
    Course c = (Course) courses.getSelectedItem();
    if (s == null || c == null) {
      Ui.showError(this, "Selecione aluno e curso.");
      return;
    }
    service.enroll(s.id(), c.id());
    saved = true;
    dispose();
  }

  private static JComponent row(String label, JComponent field) {
    JPanel p = new JPanel();
    p.setOpaque(false);
    p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
    JLabel l = new JLabel(label);
    l.setForeground(Palette.textMuted());
    l.setAlignmentX(Component.LEFT_ALIGNMENT);
    field.setAlignmentX(Component.LEFT_ALIGNMENT);
    p.add(l);
    p.add(Box.createVerticalStrut(6));
    p.add(field);
    return p;
  }
}
