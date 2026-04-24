package school.service;

import school.model.Course;
import school.model.Enrollment;
import school.model.EnrollmentStatus;
import school.persistence.SchoolData;
import school.persistence.SchoolDataStore;
import school.service.report.StudentReport;
import school.service.report.StudentReportRow;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Construtor de boletim/relatorio academico do aluno.
 */
final class StudentReportService {
  private final SchoolDataStore store;
  private final EnrollmentManagementService enrollmentService;

  StudentReportService(SchoolDataStore store, EnrollmentManagementService enrollmentService) {
    this.store = Objects.requireNonNull(store);
    this.enrollmentService = Objects.requireNonNull(enrollmentService);
  }

  StudentReport buildForStudent(String studentId) {
    List<Enrollment> enrollments = enrollmentService.listByStudent(studentId);
    SchoolData data = store.load();

    Map<String, Enrollment> latestByCourse = new HashMap<>();
    Map<String, Enrollment> latestGradedByCourse = new HashMap<>();
    for (Enrollment enrollment : enrollments) {
      latestByCourse.merge(
          enrollment.courseId(),
          enrollment,
          (current, candidate) ->
              current.enrolledAt().isAfter(candidate.enrolledAt()) ? current : candidate);

      if (enrollment.grade().isPresent()) {
        latestGradedByCourse.merge(
            enrollment.courseId(),
            enrollment,
            (current, candidate) ->
                current.enrolledAt().isAfter(candidate.enrolledAt()) ? current : candidate);
      }
    }

    List<StudentReportRow> rows = new ArrayList<>();
    for (Map.Entry<String, Enrollment> entry : latestByCourse.entrySet()) {
      String courseId = entry.getKey();
      Enrollment chosen = latestGradedByCourse.getOrDefault(courseId, entry.getValue());
      Course course = data.courses().get(courseId);
      String courseName = course == null ? courseId : course.name();
      int workloadHours = course == null ? 0 : course.workloadHours();
      Double grade = chosen.grade().isPresent() ? chosen.grade().getAsDouble() : null;
      rows.add(
          new StudentReportRow(
              courseId,
              courseName,
              workloadHours,
              chosen.status(),
              grade,
              chosen.enrolledAt()));
    }
    rows.sort(Comparator.comparing(StudentReportRow::courseName, String.CASE_INSENSITIVE_ORDER));
    return buildAggregate(rows);
  }

  private static StudentReport buildAggregate(List<StudentReportRow> rows) {
    int total = rows.size();
    int completed = 0;
    int graded = 0;
    int passed = 0;
    double sum = 0;
    double weightedSum = 0;
    int weightedHours = 0;

    for (StudentReportRow row : rows) {
      if (row.status() == EnrollmentStatus.COMPLETED) completed++;
      if (row.grade() == null) continue;

      graded++;
      sum += row.grade();
      if (row.grade() >= 10.0) passed++;
      if (row.workloadHours() > 0) {
        weightedSum += row.grade() * row.workloadHours();
        weightedHours += row.workloadHours();
      }
    }

    Double average = graded == 0 ? null : (sum / graded);
    Double weightedAverage = (graded == 0 || weightedHours == 0) ? null : (weightedSum / weightedHours);
    return new StudentReport(rows, total, completed, graded, passed, average, weightedAverage);
  }
}

