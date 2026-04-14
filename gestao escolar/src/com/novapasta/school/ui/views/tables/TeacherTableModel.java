package com.novapasta.school.ui.views.tables;

import com.novapasta.school.model.Teacher;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** {@link javax.swing.table.TableModel} para listar professores na UI. */
public final class TeacherTableModel extends AbstractTableModel {
  private final List<Teacher> rows = new ArrayList<>();
  private static final String[] COLS = {"ID", "Nome", "Email", "Telefone", "Area"};

  public void setRows(List<Teacher> teachers) {
    rows.clear();
    if (teachers != null) rows.addAll(teachers);
    fireTableDataChanged();
  }

  public Teacher getAt(int row) {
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
    Teacher t = rows.get(rowIndex);
    return switch (columnIndex) {
      case 0 -> t.id();
      case 1 -> t.fullName();
      case 2 -> t.email();
      case 3 -> t.phone();
      case 4 -> t.subjectArea();
      default -> "";
    };
  }
}
