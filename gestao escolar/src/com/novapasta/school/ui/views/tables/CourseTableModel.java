package com.novapasta.school.ui.views.tables;

import com.novapasta.school.model.Course;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** {@link javax.swing.table.TableModel} para listar cursos na UI. */
public final class CourseTableModel extends AbstractTableModel {
  private final List<Course> rows = new ArrayList<>();
  private static final String[] COLS = {"ID", "Nome", "Carga (h)", "Descricao"};

  public void setRows(List<Course> courses) {
    rows.clear();
    if (courses != null) rows.addAll(courses);
    fireTableDataChanged();
  }

  public Course getAt(int row) {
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
    Course c = rows.get(rowIndex);
    return switch (columnIndex) {
      case 0 -> c.id();
      case 1 -> c.name();
      case 2 -> c.workloadHours();
      case 3 -> c.description();
      default -> "";
    };
  }
}
