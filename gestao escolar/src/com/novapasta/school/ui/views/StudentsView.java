package com.novapasta.school.ui.views;

import com.novapasta.school.model.Student;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.responsive.Breakpoint;
import com.novapasta.school.ui.responsive.Responsive;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;
import com.novapasta.school.ui.views.common.PageHeader;
import com.novapasta.school.ui.views.common.PageHeaderActions;
import com.novapasta.school.ui.views.dialogs.StudentDialog;
import com.novapasta.school.ui.views.dialogs.StudentProfileDialog;
import com.novapasta.school.ui.views.tables.StudentTableModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

/**
 * Página de gestão de alunos.
 *
 * <p>Lista/pesquisa, abre diálogos de criação/edição/perfil e delega operações no serviço.</p>
 */
public final class StudentsView extends JPanel implements Responsive {
  private final SchoolService service;
  private final JTextField search = new JTextField();
  private final StudentTableModel model = new StudentTableModel();
  private final JTable table = new JTable(model);

  public StudentsView(SchoolService service) {
    this.service = service;
    setLayout(new BorderLayout());
    setOpaque(false);

    JPanel header = PageHeader.build("Alunos", "Criar, editar e gerir alunos");

    JPanel actions = PageHeaderActions.get(header);
    JButton add = new ModernButton("Novo", ModernButton.Variant.PRIMARY);
    JButton edit = new ModernButton("Editar", ModernButton.Variant.SECONDARY);
    JButton profile = new ModernButton("Perfil", ModernButton.Variant.SECONDARY);
    JButton del = new ModernButton("Apagar", ModernButton.Variant.DANGER);
    actions.add(add);
    actions.add(edit);
    actions.add(profile);
    actions.add(del);

    JPanel toolbar = new JPanel(new BorderLayout(10, 0));
    toolbar.setOpaque(false);
    toolbar.setBorder(BorderFactory.createEmptyBorder(14, 18, 12, 18));
    JLabel s = new JLabel("Pesquisar:");
    s.setForeground(Palette.textMuted());
    toolbar.add(s, BorderLayout.WEST);
    toolbar.add(search, BorderLayout.CENTER);

    // Make the list readable and allow horizontal scrolling for long emails/names.
    table.setRowHeight(30);
    table.setFillsViewportHeight(true);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setAutoCreateRowSorter(true);
    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    try {
      table.getColumnModel().getColumn(0).setPreferredWidth(120); // ID
      table.getColumnModel().getColumn(1).setPreferredWidth(260); // Nome
      table.getColumnModel().getColumn(2).setPreferredWidth(320); // Email
      table.getColumnModel().getColumn(3).setPreferredWidth(150); // Telefone
      table.getColumnModel().getColumn(4).setPreferredWidth(120); // Nascimento
    } catch (Exception ignored) {
    }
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
                  StudentDialog dlg =
                      new StudentDialog(SwingUtilities.getWindowAncestor(this), service, null);
                  dlg.setVisible(true);
                  if (dlg.isSaved()) refresh();
                }));

    edit.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  Student s1 = getSelected();
                  if (s1 == null) {
                    Ui.showInfo(this, "Selecione um aluno.");
                    return;
                  }
                  StudentDialog dlg =
                      new StudentDialog(SwingUtilities.getWindowAncestor(this), service, s1);
                  dlg.setVisible(true);
                  if (dlg.isSaved()) refresh();
                }));

    profile.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  Student s1 = getSelected();
                  if (s1 == null) {
                    Ui.showInfo(this, "Selecione um aluno.");
                    return;
                  }
                  StudentProfileDialog dlg =
                      new StudentProfileDialog(SwingUtilities.getWindowAncestor(this), service, s1);
                  dlg.setVisible(true);
                }));

    del.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  Student s1 = getSelected();
                  if (s1 == null) {
                    Ui.showInfo(this, "Selecione um aluno.");
                    return;
                  }
                  int res =
                      JOptionPane.showConfirmDialog(
                          this,
                          "Apagar aluno " + s1.fullName() + "?",
                          "Confirmar",
                          JOptionPane.YES_NO_OPTION,
                          JOptionPane.WARNING_MESSAGE);
                  if (res != JOptionPane.YES_OPTION) return;
                  service.deleteStudent(s1.id());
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

    table.addMouseListener(
        new java.awt.event.MouseAdapter() {
          @Override
          public void mouseClicked(java.awt.event.MouseEvent e) {
            if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
              Ui.runGuarded(
                  StudentsView.this,
                  () -> {
                    Student s1 = getSelected();
                    if (s1 == null) return;
                    StudentProfileDialog dlg =
                        new StudentProfileDialog(
                            SwingUtilities.getWindowAncestor(StudentsView.this), service, s1);
                    dlg.setVisible(true);
                  });
            }
          }
        });
  }

  private Student getSelected() {
    int row = table.getSelectedRow();
    if (row < 0) return null;
    int modelRow = table.convertRowIndexToModel(row);
    return model.getAt(modelRow);
  }

  private void refresh() {
    model.setRows(service.listStudents(search.getText()));
  }

  @Override
  public void onBreakpoint(Breakpoint breakpoint) {}
}
