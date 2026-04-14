package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.model.Role;
import com.novapasta.school.model.User;
import com.novapasta.school.service.AuthService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;

import javax.swing.*;
import java.awt.*;

/** Diálogo para criar um utilizador (username, password e role). */
public final class UserDialog extends JDialog {
  private final AuthService authService;
  private final User existing;

  private final JTextField username = new JTextField();
  private final JComboBox<Role> role = new JComboBox<>(Role.values());
  private final JPasswordField password = new JPasswordField();

  private boolean saved;

  public UserDialog(Window owner, AuthService authService, User existing) {
    super(owner, existing == null ? "Novo utilizador" : "Editar utilizador", ModalityType.APPLICATION_MODAL);
    this.authService = authService;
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

    form.add(row("Utilizador", username), gc);
    gc.gridy++;
    form.add(row("Role", role), gc);
    gc.gridy++;
    form.add(row(existing == null ? "Palavra-passe" : "Nova palavra-passe (opcional)", password), gc);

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
      username.setText(existing.username());
      username.setEnabled(false);
      role.setSelectedItem(existing.role());
    }

    getRootPane().setDefaultButton(save);
    setSize(560, 360);
    setLocationRelativeTo(owner);
  }

  public boolean isSaved() {
    return saved;
  }

  private void onSave() {
    String u = username.getText();
    Role r = (Role) role.getSelectedItem();
    char[] p = password.getPassword();
    try {
      if (existing == null) {
        authService.createUser(u, p, r);
      } else {
        authService.updateUserRole(existing.username(), r);
        if (p.length > 0) {
          authService.resetPassword(existing.username(), p);
        }
      }
      saved = true;
      dispose();
    } finally {
      for (int i = 0; i < p.length; i++) p[i] = 0;
      password.setText("");
    }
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
