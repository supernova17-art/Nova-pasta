package com.novapasta.school.ui.views.dialogs;

import com.novapasta.school.model.Student;
import com.novapasta.school.service.SchoolService;
import com.novapasta.school.service.report.StudentReport;
import com.novapasta.school.ui.components.ModernButton;
import com.novapasta.school.ui.paint.RoundedPanel;
import com.novapasta.school.ui.theme.Palette;
import com.novapasta.school.ui.views.tables.StudentGradesTableModel;

import javax.swing.*;
import java.awt.*;

/** Diálogo para visualizar resultados/notas do aluno (com base num relatório do serviço). */
public final class StudentResultsDialog extends JDialog {
  public StudentResultsDialog(Window owner, SchoolService service, Student student) {
    super(owner, "Resultados", ModalityType.APPLICATION_MODAL);
    setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    JLabel title = new JLabel("Resultados");
    title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
    JLabel sub = new JLabel(student.fullName() + "  •  ID: " + student.id());
    sub.setForeground(Palette.textMuted());

    JPanel head = new JPanel();
    head.setOpaque(false);
    head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
    head.add(title);
    head.add(Box.createVerticalStrut(4));
    head.add(sub);

    StudentGradesTableModel model = new StudentGradesTableModel(service);
    StudentReport report = service.buildStudentReport(student.id());
    model.setRows(report.rows());

    JTable table = new JTable(model);
    table.setRowHeight(30);
    table.setFillsViewportHeight(true);
    table.setAutoCreateRowSorter(true);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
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

    JButton close = new ModernButton("Fechar", ModernButton.Variant.GHOST);
    close.addActionListener(e -> dispose());
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
    actions.setOpaque(false);
    actions.add(close);

    JPanel content = new JPanel(new BorderLayout(0, 10));
    content.setOpaque(false);
    content.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    content.add(head, BorderLayout.NORTH);
    content.add(surface, BorderLayout.CENTER);
    content.add(actions, BorderLayout.SOUTH);

    RoundedPanel card = new RoundedPanel(22, Palette.surface(), Palette.border());
    card.setLayout(new BorderLayout());
    card.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
    card.add(content, BorderLayout.CENTER);

    JPanel root = new JPanel(new GridBagLayout());
    root.setBackground(Palette.appBackground());
    root.add(card);
    setContentPane(root);

    setMinimumSize(new Dimension(980, 640));
    setSize(1140, 720);
    setLocationRelativeTo(owner);
  }
}
