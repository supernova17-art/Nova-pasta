package com.novapasta.school.ui.views;

import com.novapasta.school.model.Enrollment;
import com.novapasta.school.model.EnrollmentStatus;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.responsive.Breakpoint;
import com.novapasta.school.ui.responsive.Responsive;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.util.Ui;
import com.novapasta.school.ui.views.common.PageHeader;
import com.novapasta.school.ui.views.common.PageHeaderActions;
import com.novapasta.school.ui.views.dialogs.EnrollDialog;
import com.novapasta.school.ui.views.tables.EnrollmentTableModel;

import javax.swing.*;
import java.awt.*;

/**
 * Página de gestão de matrículas (inscrições).
 *
 * <p>Lista/filtra e abre diálogos para criar/editar estado/nota.</p>
 */
public final class EnrollmentsView extends JPanel implements Responsive {
  private final SchoolService service;
  private final EnrollmentTableModel model;
  private final JTable table;

  public EnrollmentsView(SchoolService service) {
    this.service = service;
    this.model = new EnrollmentTableModel(service);
    this.table = new JTable(model);

    setLayout(new BorderLayout());
    setOpaque(false);

    JPanel header = PageHeader.build("Matriculas", "Matricular alunos, gerir estado e notas");
    JPanel actions = PageHeaderActions.get(header);
    JButton add = new ModernButton("Matricular", ModernButton.Variant.PRIMARY);
    JButton status = new ModernButton("Estado", ModernButton.Variant.SECONDARY);
    JButton grade = new ModernButton("Nota", ModernButton.Variant.SECONDARY);
    actions.add(add);
    actions.add(status);
    actions.add(grade);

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
    body.setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
    body.add(surface, BorderLayout.CENTER);

    add(header, BorderLayout.NORTH);
    add(body, BorderLayout.CENTER);

    add.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  EnrollDialog dlg = new EnrollDialog(SwingUtilities.getWindowAncestor(this), service);
                  dlg.setVisible(true);
                  if (dlg.isSaved()) refresh();
                }));

    status.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  Enrollment enr = getSelected();
                  if (enr == null) {
                    Ui.showInfo(this, "Selecione uma matricula.");
                    return;
                  }
                  EnrollmentStatus next =
                      (EnrollmentStatus)
                          JOptionPane.showInputDialog(
                              this,
                              "Selecionar estado:",
                              "Estado",
                              JOptionPane.QUESTION_MESSAGE,
                              null,
                              EnrollmentStatus.values(),
                              enr.status());
                  if (next == null) return;
                  service.setEnrollmentStatus(enr.id(), next);
                  refresh();
                }));

    grade.addActionListener(
        e ->
            Ui.runGuarded(
                this,
                () -> {
                  Enrollment enr = getSelected();
                  if (enr == null) {
                    Ui.showInfo(this, "Selecione uma matricula.");
                    return;
                  }
                  String cur = enr.grade().isPresent() ? Double.toString(enr.grade().getAsDouble()) : "";
                  String val = JOptionPane.showInputDialog(this, "Nota (0-20):", cur);
                  if (val == null) return;
                  Double g = val.isBlank() ? null : Double.parseDouble(val.trim());
                  service.setEnrollmentGrade(enr.id(), g);
                  refresh();
                }));

    refresh();
  }

  private Enrollment getSelected() {
    int row = table.getSelectedRow();
    if (row < 0) return null;
    int modelRow = table.convertRowIndexToModel(row);
    return model.getAt(modelRow);
  }

  private void refresh() {
    model.reload();
  }

  @Override
  public void onBreakpoint(Breakpoint breakpoint) {}
}
