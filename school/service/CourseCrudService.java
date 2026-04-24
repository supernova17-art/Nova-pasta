package school.service;

import school.model.Course;
import school.model.CourseSession;
import school.persistence.SchoolData;
import school.persistence.SchoolDataStore;
import school.util.DefaultSchedules;
import school.util.Ids;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servico especializado em operacoes de cursos.
 */
final class CourseCrudService {
  private final SchoolDataStore store;

  CourseCrudService(SchoolDataStore store) {
    this.store = Objects.requireNonNull(store);
  }

  List<Course> list(String query) {
    String q = query == null ? "" : query.trim().toLowerCase();
    return store.load().courses().values().stream()
        .filter(
            course ->
                q.isEmpty()
                    || course.name().toLowerCase().contains(q)
                    || course.description().toLowerCase().contains(q))
        .sorted(Comparator.comparing(Course::name, String.CASE_INSENSITIVE_ORDER))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  int count() {
    return store.load().courses().size();
  }

  Course create(String name, String description, int workloadHours) {
    EntityValidation.validateRequired(name, "Nome do curso");
    validateWorkload(workloadHours);

    Course created =
        new Course(
            Ids.newId("CRS"),
            name.trim(),
            EntityValidation.safeTrim(description),
            workloadHours);

    SchoolData data = store.load();
    data.putCourse(created);
    ensureCourseSchedule(data, created.id());
    store.save();
    return created;
  }

  Course update(String id, String name, String description, int workloadHours) {
    Objects.requireNonNull(id);
    EntityValidation.validateRequired(name, "Nome do curso");
    validateWorkload(workloadHours);

    SchoolData data = store.load();
    if (!data.courses().containsKey(id)) throw new ValidationException("Curso nao encontrado.");

    Course updated = new Course(id, name.trim(), EntityValidation.safeTrim(description), workloadHours);
    data.putCourse(updated);
    store.save();
    return updated;
  }

  void delete(String id) {
    Objects.requireNonNull(id);
    SchoolData data = store.load();
    data.courses().remove(id);
    // Remove dependencias para nao deixar matriculas/horarios orfaos.
    data.enrollments().values().removeIf(enrollment -> enrollment.courseId().equals(id));
    data.courseSessions().remove(id);
    store.save();
  }

  Optional<Course> findById(String id) {
    if (id == null) return Optional.empty();
    return Optional.ofNullable(store.load().courses().get(id));
  }

  private static void validateWorkload(int workloadHours) {
    if (workloadHours < 0) throw new ValidationException("Carga horaria invalida.");
  }

  private static void ensureCourseSchedule(SchoolData data, String courseId) {
    List<CourseSession> current = data.courseSessions().get(courseId);
    if (current != null && !current.isEmpty()) return;
    data.putCourseSessions(courseId, DefaultSchedules.buildForCourse(courseId));
  }
}

