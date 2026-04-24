package school.service;

import school.model.Student;
import school.persistence.SchoolData;
import school.persistence.SchoolDataStore;
import school.util.Ids;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Servico especializado em operacoes de alunos.
 *
 * <p>Aplicamos o principio de responsabilidade unica: esta classe trata apenas
 * de CRUD e pesquisa de {@link Student}.</p>
 */
final class StudentCrudService {
  private final SchoolDataStore store;

  StudentCrudService(SchoolDataStore store) {
    this.store = Objects.requireNonNull(store);
  }

  List<Student> list(String query) {
    String q = query == null ? "" : query.trim().toLowerCase();
    return store.load().students().values().stream()
        .filter(
            student ->
                q.isEmpty()
                    || student.fullName().toLowerCase().contains(q)
                    || student.email().toLowerCase().contains(q)
                    || student.phone().toLowerCase().contains(q))
        .sorted(Comparator.comparing(Student::fullName, String.CASE_INSENSITIVE_ORDER))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  int count() {
    return store.load().students().size();
  }

  Student create(
      String firstName, String lastName, String email, String phone, LocalDate birthDate) {
    EntityValidation.validateRequired(firstName, "Primeiro nome");
    EntityValidation.validateRequired(lastName, "Ultimo nome");
    EntityValidation.validateEmail(email);

    Student created =
        new Student(
            Ids.newId("STU"),
            firstName.trim(),
            lastName.trim(),
            EntityValidation.safeTrim(email),
            EntityValidation.safeTrim(phone),
            birthDate);

    SchoolData data = store.load();
    data.putStudent(created);
    store.save();
    return created;
  }

  Student update(
      String id, String firstName, String lastName, String email, String phone, LocalDate birthDate) {
    Objects.requireNonNull(id);
    EntityValidation.validateRequired(firstName, "Primeiro nome");
    EntityValidation.validateRequired(lastName, "Ultimo nome");
    EntityValidation.validateEmail(email);

    SchoolData data = store.load();
    if (!data.students().containsKey(id)) throw new ValidationException("Aluno nao encontrado.");

    Student updated =
        new Student(
            id,
            firstName.trim(),
            lastName.trim(),
            EntityValidation.safeTrim(email),
            EntityValidation.safeTrim(phone),
            birthDate);
    data.putStudent(updated);
    store.save();
    return updated;
  }

  void delete(String id) {
    Objects.requireNonNull(id);
    SchoolData data = store.load();
    data.students().remove(id);
    // Remove matriculas do aluno para manter integridade referencial.
    data.enrollments().values().removeIf(enrollment -> enrollment.studentId().equals(id));
    store.save();
  }

  Optional<Student> findById(String id) {
    if (id == null) return Optional.empty();
    return Optional.ofNullable(store.load().students().get(id));
  }
}

