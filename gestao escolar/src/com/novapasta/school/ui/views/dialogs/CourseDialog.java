package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.model.Course;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;

import javax.swing.*;
import java.awt.*;

/** Diálogo para criar/editar um curso. */
public final class CourseDialog extends JDialog {
  private final SchoolService service;
  private final Course existing;

  private final JTextField name = new JTextField();
  private final JTextArea description = new JTextArea(4, 20);
  private final JSpinner hours = new JSpinner(new SpinnerNumberModel(0, 0, 2000, 1));

  private boolean saved;

  public CourseDialog(Window owner, SchoolService service, Course existing) {
    super(owner, existing == null ? "Novo curso" : "Editar curso", ModalityType.APPLICATION_MODAL);
    this.service = service;
    this.existing = existing;
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    description.setLineWrap(true);
    description.setWrapStyleWord(true);

    JPanel form = new JPanel(new GridBagLayout());
    form.setOpaque(false);
    form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.weightx = 1;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.insets = new Insets(0, 0, 10, 0);

    form.add(row("Nome", name), gc);
    gc.gridy++;
    form.add(row("Carga horaria (horas)", hours), gc);
    gc.gridy++;
    JScrollPane sc = new JScrollPane(description);
    sc.setBorder(BorderFactory.createLineBorder(Palette.border(), 1, true));
    form.add(row("Descricao", sc), gc);

    JButton save =
        new ModernButton(existing == null ? "Criar" : "Guardar", ModernButton.Variant.PRIMARY);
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

    if (existing != null) {
      name.setText(existing.name());
      description.setText(existing.description());
      hours.setValue(existing.workloadHours());
    }

    getRootPane().setDefaultButton(save);
    setSize(580, 470);
    setLocationRelativeTo(owner);
  }

  public boolean isSaved() {
    return saved;
  }

  private void onSave() {
    int h = (int) hours.getValue();
    if (existing == null) {
      service.createCourse(name.getText(), description.getText(), h);
    } else {
      service.updateCourse(existing.id(), name.getText(), description.getText(), h);
    }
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
