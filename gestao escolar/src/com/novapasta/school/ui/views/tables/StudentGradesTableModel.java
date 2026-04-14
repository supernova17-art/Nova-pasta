package com.novapasta.school.ui.views.tables;

import com.novapasta.school.service.SchoolService;
import com.novapasta.school.service.report.StudentReportRow;

import javax.swing.table.AbstractTableModel;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** {@link javax.swing.table.TableModel} para listar disciplinas/inscrições e notas de um aluno. */
public final class StudentGradesTableModel extends AbstractTableModel {
  // Service reference kept for future enhancements (e.g., lazy lookups, formatting by course settings).
  // Currently the model is fully driven by StudentReportRow values.
  private final SchoolService service;

  // Rows displayed by the JTable; one per discipline/course.
  private final List<StudentReportRow> rows = new ArrayList<>();

  // Column headers shown at the top of the JTable.
  private static final String[] COLS = {"Disciplina", "Carga (h)", "Nota", "Resultado", "Estado", "Data"};

  // Date formatter for enrollment/report date column (stored as Instant).
  private static final DateTimeFormatter DF =
      DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());

  public StudentGradesTableModel(SchoolService service) {
    // We receive the service to keep the model loosely coupled to the app's service layer.
    this.service = service;
  }

  public void setRows(List<StudentReportRow> reportRows) {
    // Replace table content and notify Swing that the data has changed.
    rows.clear();
    if (reportRows != null) rows.addAll(reportRows);
    fireTableDataChanged();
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
    // Convert a StudentReportRow into a cell value according to the requested column.
    StudentReportRow e = rows.get(rowIndex);
    String courseName = e.courseName();
    return switch (columnIndex) {
      case 0 -> courseName;
      // "Carga" is only shown when known (>0), otherwise keep it empty.
      case 1 -> e.workloadHours() <= 0 ? "-" : e.workloadHours();
      // Grade is optional; show empty when missing.
      case 2 -> e.grade() == null ? "-" : String.format("%.2f", e.grade());
      case 3 -> {
        // Result is derived from the grade (>=10 approved).
        if (e.grade() == null) {
          yield switch (e.status()) {
            case ACTIVE -> "Em curso";
            case COMPLETED -> "Sem nota";
            case CANCELED -> "Cancelado";
          };
        }
        yield e.grade() >= 10.0 ? "Aprovado" : "Reprovado";
      }
      // Enrollment status (ACTIVE / COMPLETED) as stored in the report.
      case 4 -> e.status().name();
      // Enrollment/report date (Instant) formatted as yyyy-MM-dd.
      case 5 -> DF.format(e.date());
      default -> "";
    };
  }
}
