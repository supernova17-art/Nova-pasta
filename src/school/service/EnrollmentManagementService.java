package school.service;

import school.model.Enrollment;
import school.model.EnrollmentStatus;
import school.persistence.SchoolData;
import school.persistence.SchoolDataStore;
import school.util.Ids;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Servico especializado no ciclo de vida de matriculas.
 */
final class EnrollmentManagementService {
  private final SchoolDataStore store;

  EnrollmentManagementService(SchoolDataStore store) {
    this.store = Objects.requireNonNull(store);
  }

  List<Enrollment> listAll() {
    return store.load().enrollments().values().stream()
        .sorted(Comparator.comparing(Enrollment::enrolledAt).reversed())
        .collect(Collectors.toCollection(ArrayList::new));
  }

  List<Enrollment> listByStudent(String studentId) {
    if (studentId == null || studentId.isBlank()) return List.of();
    String normalizedStudentId = studentId.trim();
    return store.load().enrollments().values().stream()
        .filter(enrollment -> enrollment.studentId().equals(normalizedStudentId))
        .sorted(Comparator.comparing(Enrollment::enrolledAt).reversed())
        .collect(Collectors.toCollection(ArrayList::new));
  }

  int countActive() {
    return (int)
        store.load().enrollments().values().stream()
            .filter(enrollment -> enrollment.status() == EnrollmentStatus.ACTIVE)
            .count();
  }

  Enrollment enroll(String studentId, String courseId) {
    EntityValidation.validateRequired(studentId, "Aluno");
    EntityValidation.validateRequired(courseId, "Curso");
    String normalizedStudentId = studentId.trim();
    String normalizedCourseId = courseId.trim();

    SchoolData data = store.load();
    if (!data.students().containsKey(normalizedStudentId)) {
      throw new ValidationException("Aluno nao encontrado.");
    }
    if (!data.courses().containsKey(normalizedCourseId)) {
      throw new ValidationException("Curso nao encontrado.");
    }

    boolean alreadyActive =
        data.enrollments().values().stream()
            .anyMatch(
                enrollment ->
                    enrollment.studentId().equals(normalizedStudentId)
                        && enrollment.courseId().equals(normalizedCourseId)
                        && enrollment.status() == EnrollmentStatus.ACTIVE);
    if (alreadyActive) {
      throw new ValidationException("Este aluno ja esta matriculado neste curso.");
    }

    Enrollment created =
        new Enrollment(
            Ids.newId("ENR"),
            normalizedStudentId,
            normalizedCourseId,
            Instant.now(),
            EnrollmentStatus.ACTIVE,
            null);
    data.putEnrollment(created);
    store.save();
    return created;
  }

  Enrollment updateStatus(String enrollmentId, EnrollmentStatus status) {
    Objects.requireNonNull(enrollmentId);
    Objects.requireNonNull(status);

    SchoolData data = store.load();
    Enrollment current = data.enrollments().get(enrollmentId);
    if (current == null) throw new ValidationException("Matricula nao encontrada.");

    Enrollment updated =
        new Enrollment(
            current.id(),
            current.studentId(),
            current.courseId(),
            current.enrolledAt(),
            status,
            current.gradeOrNull());
    data.putEnrollment(updated);
    store.save();
    return updated;
  }

  Enrollment updateGrade(String enrollmentId, Double grade) {
    Objects.requireNonNull(enrollmentId);
    if (grade != null && (grade < 0 || grade > 20)) {
      throw new ValidationException("Nota deve ser entre 0 e 20.");
    }

    SchoolData data = store.load();
    Enrollment current = data.enrollments().get(enrollmentId);
    if (current == null) throw new ValidationException("Matricula nao encontrada.");

    Enrollment updated =
        new Enrollment(
            current.id(),
            current.studentId(),
            current.courseId(),
            current.enrolledAt(),
            current.status(),
            grade);
    data.putEnrollment(updated);
    store.save();
    return updated;
  }
}

