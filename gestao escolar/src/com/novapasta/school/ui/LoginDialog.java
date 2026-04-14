package com.novapasta.school.ui;

import com.novapasta.school.model.User;
import com.novapasta.school.service.AuthService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.GradientPanel;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.paint.RoundedGradientPanel;
import com.novapasta.school.ui.theme.Palette;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Optional;

/**
 * Diálogo modal de autenticação.
 *
 * <p>Valida credenciais via {@link com.novapasta.school.service.AuthService} e expõe o utilizador
 * autenticado para o arranque da aplicação.</p>
 */
public final class LoginDialog extends JDialog {
  private final JTextField username = new JTextField();
  private final JPasswordField password = new JPasswordField();
  private final JLabel error = new JLabel(" ");
  private User authenticatedUser;

  public LoginDialog(Window owner, AuthService authService) {
    super(owner, "ISMT SCHOOL", ModalityType.APPLICATION_MODAL);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    setAlwaysOnTop(true);
    addWindowListener(
        new WindowAdapter() {
          @Override
          public void windowOpened(WindowEvent e) {
            SwingUtilities.invokeLater(
                () -> {
                  toFront();
                  requestFocus();
                });
          }
        });

    tuneField(username);
    tuneField(password);

    char defaultEcho = password.getEchoChar();
    JCheckBox showPassword = new JCheckBox("Mostrar senha");
    showPassword.setOpaque(false);
    showPassword.setForeground(Palette.textMuted());
    showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
    showPassword.addActionListener(
        e -> password.setEchoChar(showPassword.isSelected() ? (char) 0 : defaultEcho));

    JLabel formTitle = new JLabel("Entrar");
    formTitle.setFont(formTitle.getFont().deriveFont(Font.BOLD, 20f));
    formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel formSubtitle = new JLabel("Use as suas credenciais para aceder.");
    formSubtitle.setForeground(Palette.textMuted());
    formSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

    error.setForeground(Palette.danger());
    error.setAlignmentX(Component.LEFT_ALIGNMENT);

    JPanel form = new JPanel();
    form.setOpaque(false);
    form.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

    form.add(formTitle);
    form.add(Box.createVerticalStrut(6));
    form.add(formSubtitle);
    form.add(Box.createVerticalStrut(18));

    form.add(labeled("Utilizador", username));
    form.add(Box.createVerticalStrut(12));
    form.add(labeled("Palavra-passe", password));
    form.add(Box.createVerticalStrut(10));
    form.add(showPassword);
    form.add(Box.createVerticalStrut(10));
    form.add(error);
    form.add(Box.createVerticalStrut(16));

    JButton login = new ModernButton("Entrar", ModernButton.Variant.PRIMARY);
    login.addActionListener(ev -> doLogin(authService));

    JButton cancel = new ModernButton("Cancelar", ModernButton.Variant.GHOST);
    cancel.addActionListener(ev -> dispose());

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    actions.setOpaque(false);
    actions.setAlignmentX(Component.LEFT_ALIGNMENT);
    actions.add(cancel);
    actions.add(login);
    form.add(actions);

    RoundedGradientPanel hero =
        new RoundedGradientPanel(20, Palette.sidebarBg1(), Palette.sidebarBg2(), null);
    hero.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));
    hero.setPreferredSize(new Dimension(320, 420));
    hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));

    JLabel brand = new JLabel("ISMT SCHOOL");
    brand.setForeground(Color.WHITE);
    brand.setFont(brand.getFont().deriveFont(Font.BOLD, 24f));
    brand.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel tagline = new JLabel("Gestao escolar");
    tagline.setForeground(new Color(255, 255, 255, 210));
    tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel bullets =
        new JLabel(
            "<html><div>"
                + "<font color='#E5E7EB'>"
                + "- Alunos e turmas<br>"
                + "- Cursos e matriculas<br>"
                + "- Notas e calendario"
                + "</font>"
                + "</div></html>");
    bullets.setAlignmentX(Component.LEFT_ALIGNMENT);

    hero.add(brand);
    hero.add(Box.createVerticalStrut(6));
    hero.add(tagline);
    hero.add(Box.createVerticalStrut(18));
    hero.add(bullets);
    hero.add(Box.createVerticalGlue());

    JPanel content = new JPanel(new BorderLayout());
    content.setOpaque(false);
    content.add(hero, BorderLayout.WEST);
    content.add(form, BorderLayout.CENTER);

    RoundedPanel surface = new RoundedPanel(26, Palette.surface(), Palette.border());
    surface.setLayout(new BorderLayout());
    surface.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    surface.add(content, BorderLayout.CENTER);

    GradientPanel root = new GradientPanel(Palette.appBackground2(), Palette.appBackground());
    root.setLayout(new GridBagLayout());
    root.add(surface);
    setContentPane(root);

    getRootPane().setDefaultButton(login);
    registerEscapeToClose();

    setMinimumSize(new Dimension(860, 520));
    setSize(920, 560);
    setLocationRelativeTo(owner);
    SwingUtilities.invokeLater(username::requestFocusInWindow);
  }

  public boolean isAuthenticated() {
    return authenticatedUser != null;
  }

  public User getAuthenticatedUser() {
    return authenticatedUser;
  }

  private void doLogin(AuthService authService) {
    error.setText(" ");
    String u = username.getText();
    char[] p = password.getPassword();
    try {
      Optional<User> user = authService.authenticate(u, p);
      if (user.isEmpty()) {
        error.setText("Credenciais invalidas.");
        password.setText("");
        password.requestFocusInWindow();
        return;
      }
      authenticatedUser = user.get();
      dispose();
    } finally {
      for (int i = 0; i < p.length; i++) p[i] = 0;
    }
  }

  private static void tuneField(JComponent field) {
    field.setPreferredSize(new Dimension(10, 42));
    field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    field.setMinimumSize(new Dimension(240, 42));
    field.setFont(field.getFont().deriveFont(14f));

    Border current = field.getBorder();
    if (current != null) {
      field.setBorder(
          BorderFactory.createCompoundBorder(current, BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    if (field instanceof JTextField tf) {
      tf.setColumns(22);
    }
  }

  private static JComponent labeled(String label, JComponent field) {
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
    p.setAlignmentX(Component.LEFT_ALIGNMENT);
    return p;
  }

  private void registerEscapeToClose() {
    getRootPane()
        .registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
  }
}
