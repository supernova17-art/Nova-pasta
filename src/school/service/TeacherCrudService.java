package school.service;

import school.model.Teacher;
import school.persistence.SchoolData;
import school.persistence.SchoolDataStore;
import school.util.Ids;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Servico especializado em CRUD de professores.
 */
final class TeacherCrudService {
  private final SchoolDataStore store;

  TeacherCrudService(SchoolDataStore store) {
    this.store = Objects.requireNonNull(store);
  }

  List<Teacher> list(String query) {
    String q = query == null ? "" : query.trim().toLowerCase();
    return store.load().teachers().values().stream()
        .filter(
            teacher ->
                q.isEmpty()
                    || teacher.fullName().toLowerCase().contains(q)
                    || teacher.email().toLowerCase().contains(q)
                    || teacher.subjectArea().toLowerCase().contains(q))
        .sorted(Comparator.comparing(Teacher::fullName, String.CASE_INSENSITIVE_ORDER))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  int count() {
    return store.load().teachers().size();
  }

  Teacher create(
      String firstName, String lastName, String email, String phone, String subjectArea) {
    EntityValidation.validateRequired(firstName, "Primeiro nome");
    EntityValidation.validateRequired(lastName, "Ultimo nome");
    EntityValidation.validateEmail(email);

    Teacher created =
        new Teacher(
            Ids.newId("TEA"),
            firstName.trim(),
            lastName.trim(),
            EntityValidation.safeTrim(email),
            EntityValidation.safeTrim(phone),
            EntityValidation.safeTrim(subjectArea));
    SchoolData data = store.load();
    data.putTeacher(created);
    store.save();
    return created;
  }

  Teacher update(
      String id, String firstName, String lastName, String email, String phone, String subjectArea) {
    Objects.requireNonNull(id);
    EntityValidation.validateRequired(firstName, "Primeiro nome");
    EntityValidation.validateRequired(lastName, "Ultimo nome");
    EntityValidation.validateEmail(email);

    SchoolData data = store.load();
    if (!data.teachers().containsKey(id)) throw new ValidationException("Professor nao encontrado.");

    Teacher updated =
        new Teacher(
            id,
            firstName.trim(),
            lastName.trim(),
            EntityValidation.safeTrim(email),
            EntityValidation.safeTrim(phone),
            EntityValidation.safeTrim(subjectArea));
    data.putTeacher(updated);
    store.save();
    return updated;
  }

  void delete(String id) {
    Objects.requireNonNull(id);
    SchoolData data = store.load();
    data.teachers().remove(id);
    store.save();
  }
}

