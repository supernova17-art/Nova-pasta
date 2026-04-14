package com.novapasta.school.ui.views;

import com.novapasta.school.model.Teacher;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.responsive.Breakpoint;
import com.novapasta.school.ui.responsive.Responsive;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;
import com.novapasta.school.ui.views.common.PageHeader;
import com.novapasta.school.ui.views.common.PageHeaderActions;
import com.novapasta.school.ui.views.dialogs.TeacherDialog;
import com.novapasta.school.ui.views.tables.TeacherTableModel;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

/**
 * Página de gestão de professores.
 *
 * <p>CRUD e pesquisa, usando a camada de serviço e diálogos dedicados.</p>
 */
public final class TeachersView extends JPanel implements Responsive {
  private final SchoolService service;
  private final JTextField search = new JTextField();
  private final TeacherTableModel model = new TeacherTableModel();
  private final JTable table = new JTable(model);

  public TeachersView(SchoolService service) {
    this.service = service;
    setLayout(new BorderLayout());
    setOpaque(false);

    JPanel header = PageHeader.build("Professores", "Equipa docente e areas");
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
                  TeacherDialog dlg =
                      new TeacherDialog(SwingUtilities.getWindowAncestor(this), service, null);
                  dlg.setVisible(true);
                  if (dlg.isSaved()) refresh();
                }));

    edit.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  Teacher t = getSelected();
                  if (t == null) {
                    Ui.showInfo(this, "Selecione um professor.");
                    return;
                  }
                  TeacherDialog dlg =
                      new TeacherDialog(SwingUtilities.getWindowAncestor(this), service, t);
                  dlg.setVisible(true);
                  if (dlg.isSaved()) refresh();
                }));

    del.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  Teacher t = getSelected();
                  if (t == null) {
                    Ui.showInfo(this, "Selecione um professor.");
                    return;
                  }
                  int res =
                      JOptionPane.showConfirmDialog(
                          this,
                          "Apagar professor " + t.fullName() + "?",
                          "Confirmar",
                          JOptionPane.YES_NO_OPTION,
                          JOptionPane.WARNING_MESSAGE);
                  if (res != JOptionPane.YES_OPTION) return;
                  service.deleteTeacher(t.id());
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

  private Teacher getSelected() {
    int row = table.getSelectedRow();
    if (row < 0) return null;
    int modelRow = table.convertRowIndexToModel(row);
    return model.getAt(modelRow);
  }

  private void refresh() {
    model.setRows(service.listTeachers(search.getText()));
  }

  @Override
  public void onBreakpoint(Breakpoint breakpoint) {}
}
