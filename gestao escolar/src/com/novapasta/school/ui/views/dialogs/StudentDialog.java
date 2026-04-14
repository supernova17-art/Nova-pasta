package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.model.Student;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

/** Diálogo para criar/editar um aluno. */
public final class StudentDialog extends JDialog {
  private final SchoolService service;
  private final Student existing;

  private final JTextField firstName = new JTextField();
  private final JTextField lastName = new JTextField();
  private final JTextField email = new JTextField();
  private final JTextField phone = new JTextField();
  private final JTextField birth = new JTextField();

  private boolean saved;

  public StudentDialog(Window owner, SchoolService service, Student existing) {
    super(owner, existing == null ? "Novo aluno" : "Editar aluno", ModalityType.APPLICATION_MODAL);
    this.service = service;
    this.existing = existing;
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    JPanel form = new JPanel(new GridBagLayout());
    form.setOpaque(false);
    form.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.weightx = 1;
    gc.fill = GridBagConstraints.HORIZONTAL;
    gc.insets = new Insets(0, 0, 10, 0);

    form.add(row("Primeiro nome", firstName), gc);
    gc.gridy++;
    form.add(row("Ultimo nome", lastName), gc);
    gc.gridy++;
    form.add(row("Email", email), gc);
    gc.gridy++;
    form.add(row("Telefone", phone), gc);
    gc.gridy++;
    form.add(row("Nascimento (YYYY-MM-DD)", birth), gc);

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
      firstName.setText(existing.firstName());
      lastName.setText(existing.lastName());
      email.setText(existing.email());
      phone.setText(existing.phone());
      birth.setText(existing.birthDate() == null ? "" : existing.birthDate().toString());
    }

    getRootPane().setDefaultButton(save);
    setSize(540, 440);
    setLocationRelativeTo(owner);
  }

  public boolean isSaved() {
    return saved;
  }

  private void onSave() {
    LocalDate d = null;
    if (!birth.getText().isBlank()) {
      d = LocalDate.parse(birth.getText().trim());
    }
    if (existing == null) {
      service.createStudent(
          firstName.getText(), lastName.getText(), email.getText(), phone.getText(), d);
    } else {
      service.updateStudent(
          existing.id(),
          firstName.getText(),
          lastName.getText(),
          email.getText(),
          phone.getText(),
          d);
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
