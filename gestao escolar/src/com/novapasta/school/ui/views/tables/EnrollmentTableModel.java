package com.novapasta.school.ui.views.tables;

import com.novapasta.school.model.Course;
import com.novapasta.school.model.Enrollment;
import com.novapasta.school.model.Student;
import com.novapasta.school.service.SchoolService;

import javax.swing.table.AbstractTableModel;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** {@link javax.swing.table.TableModel} para listar matrículas (inscrições) na UI. */
public final class EnrollmentTableModel extends AbstractTableModel {
  private final SchoolService service;
  private final List<Enrollment> rows = new ArrayList<>();
  private static final String[] COLS = {"ID", "Aluno", "Curso", "Estado", "Nota", "Data"};
  private static final DateTimeFormatter DF =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

  public EnrollmentTableModel(SchoolService service) {
    this.service = service;
  }

  public void reload() {
    rows.clear();
    rows.addAll(service.listEnrollments());
    fireTableDataChanged();
  }

  public Enrollment getAt(int row) {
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
    Enrollment e = rows.get(rowIndex);
    String student = service.findStudent(e.studentId()).map(Student::fullName).orElse(e.studentId());
    String course = service.findCourse(e.courseId()).map(Course::name).orElse(e.courseId());
    return switch (columnIndex) {
      case 0 -> e.id();
      case 1 -> student;
      case 2 -> course;
      case 3 -> e.status().name();
      case 4 -> e.grade().isPresent() ? e.grade().getAsDouble() : "";
      case 5 -> DF.format(e.enrolledAt());
      default -> "";
    };
  }
}
