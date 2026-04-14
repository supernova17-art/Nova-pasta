package com.novapasta.school.ui.views.tables;

import com.novapasta.school.model.User;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** {@link javax.swing.table.TableModel} para listar utilizadores na UI (admin). */
public final class UserTableModel extends AbstractTableModel {
  private final List<User> rows = new ArrayList<>();
  private static final String[] COLS = {"Utilizador", "Role"};

  public void setRows(List<User> users) {
    rows.clear();
    if (users != null) rows.addAll(users);
    fireTableDataChanged();
  }

  public User getAt(int row) {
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
    User u = rows.get(rowIndex);
    return switch (columnIndex) {
      case 0 -> u.username();
      case 1 -> u.role().name();
      default -> "";
    };
  }
}
