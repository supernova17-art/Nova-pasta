package com.novapasta.school.ui.views.tables;

import com.novapasta.school.model.Student;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** {@link javax.swing.table.TableModel} para listar alunos na UI. */
public final class StudentTableModel extends AbstractTableModel {
  private final List<Student> rows = new ArrayList<>();
  private static final String[] COLS = {"ID", "Nome", "Email", "Telefone", "Nascimento"};
  private static final DateTimeFormatter DF = DateTimeFormatter.ISO_LOCAL_DATE;

  public void setRows(List<Student> students) {
    rows.clear();
    if (students != null) rows.addAll(students);
    fireTableDataChanged();
  }

  public Student getAt(int row) {
    return rows.get(row);
  }

  @Override
  public int getRowCount() {
    return rows.size();
  }

  @Override
  public int getColumnCount() {
    return COLS.length;
  }

  @Override
  public String getColumnName(int column) {
    return COLS[column];
  }

  @Override
  public Object getValueAt(int rowIndex, int columnIndex) {
    Student s = rows.get(rowIndex);
    return switch (columnIndex) {
      case 0 -> s.id();
      case 1 -> s.fullName();
      case 2 -> s.email();
      case 3 -> s.phone();
      case 4 -> s.birthDate() == null ? "" : DF.format(s.birthDate());
      default -> "";
    };
  }
}
