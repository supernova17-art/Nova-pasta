package com.novapasta.school.ui.views;

import com.novapasta.school.service.AuthService;
import com.novapasta.school.model.User;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.responsive.Breakpoint;
import com.novapasta.school.ui.responsive.Responsive;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;
import com.novapasta.school.ui.views.common.PageHeader;
import com.novapasta.school.ui.views.common.PageHeaderActions;
import com.novapasta.school.ui.views.dialogs.UserDialog;
import com.novapasta.school.ui.views.tables.UserTableModel;

import javax.swing.*;
import java.awt.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Página de gestão de utilizadores (admin).
 *
 * <p>Lista, cria, altera role e repõe password via {@link com.novapasta.school.service.AuthService}.</p>
 */
public final class UsersView extends JPanel implements Responsive {
  private final AuthService authService;
  private final JTextField search = new JTextField();
  private final UserTableModel model = new UserTableModel();
  private final JTable table = new JTable(model);

  public UsersView(AuthService authService) {
    this.authService = authService;
    setLayout(new BorderLayout());
    setOpaque(false);

    JPanel header = PageHeader.build("Utilizadores", "Gestao de contas (Admin)");
    JPanel actions = PageHeaderActions.get(header);
    JButton add = new ModernButton("Novo", ModernButton.Variant.PRIMARY);
    JButton edit = new ModernButton("Editar", ModernButton.Variant.SECONDARY);
    JButton del = new ModernButton("Apagar", ModernButton.Variant.DANGER);
    actions.add(add);
    actions.add(edit);
    actions.add(del);

    JPanel toolbar = new JPanel(new BorderLayout(10, 0));
    toolbar.setOpaque(false);
    toolbar.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));
    JLabel s = new JLabel("Pesquisar:");
    s.setForeground(Palette.textMuted());
    toolbar.add(s, BorderLayout.WEST);
    toolbar.add(search, BorderLayout.CENTER);

    table.setRowHeight(28);
    table.setFillsViewportHeight(true);
    JScrollPane scroll = new JScrollPane(table);
    scroll.setBorder(BorderFactory.createEmptyBorder());

    RoundedPanel surface = new RoundedPanel(18, Palette.surface(), Palette.border());
    surface.setLayout(new BorderLayout());
    surface.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    surface.add(scroll, BorderLayout.CENTER);

    JPanel body = new JPanel(new BorderLayout());
    body.setOpaque(false);
    body.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 18));
    body.add(surface, BorderLayout.CENTER);

    JPanel top = new JPanel();
    top.setOpaque(false);
    top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
    top.add(header);
    top.add(toolbar);

    add(top, BorderLayout.NORTH);
    add(body, BorderLayout.CENTER);

    add.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  UserDialog dlg =
                      new UserDialog(SwingUtilities.getWindowAncestor(this), authService, null);
                  dlg.setVisible(true);
                  if (dlg.isSaved()) refresh();
                }));

    edit.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  User u = getSelected();
                  if (u == null) {
                    Ui.showInfo(this, "Selecione um utilizador.");
                    return;
                  }
                  UserDialog dlg =
                      new UserDialog(SwingUtilities.getWindowAncestor(this), authService, u);
                  dlg.setVisible(true);
                  if (dlg.isSaved()) refresh();
                }));

    del.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  User u = getSelected();
                  if (u == null) {
                    Ui.showInfo(this, "Selecione um utilizador.");
                    return;
                  }
                  int res =
                      JOptionPane.showConfirmDialog(
                          this,
                          "Apagar utilizador " + u.username() + "?",
                          "Confirmar",
                          JOptionPane.YES_NO_OPTION,
                          JOptionPane.WARNING_MESSAGE);
                  if (res != JOptionPane.YES_OPTION) return;
                  authService.deleteUser(u.username());
                  refresh();
                }));

    search
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {
              @Override
              public void insertUpdate(DocumentEvent e) {
                refresh();
              }

              @Override
              public void removeUpdate(DocumentEvent e) {
                refresh();
              }

              @Override
              public void changedUpdate(DocumentEvent e) {
                refresh();
              }
            });

    refresh();
  }

  @Override
  public void onBreakpoint(Breakpoint breakpoint) {}

  private User getSelected() {
    int row = table.getSelectedRow();
    if (row < 0) return null;
    int modelRow = table.convertRowIndexToModel(row);
    return model.getAt(modelRow);
  }

  private void refresh() {
    model.setRows(authService.listUsers(search.getText()));
  }
}
