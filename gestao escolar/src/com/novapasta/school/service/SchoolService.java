package com.novapasta.school.service;

import com.novapasta.school.model.Course;
import com.novapasta.school.model.CourseSession;
import com.novapasta.school.model.Enrollment;
import com.novapasta.school.model.EnrollmentStatus;
import com.novapasta.school.model.Student;
import com.novapasta.school.model.Teacher;
import com.novapasta.school.persistence.SchoolData;
import com.novapasta.school.persistence.SchoolDataStore;
import com.novapasta.school.service.report.StudentReport;
import com.novapasta.school.service.report.StudentReportRow;
import com.novapasta.school.service.schedule.StudentScheduleRow;
import com.novapasta.school.util.DefaultSchedules;
import com.novapasta.school.util.Ids;

import java.time.Instant;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Serviço principal (lógica de negócio) da aplicação.
 *
 * <p>Centraliza operações de:
 *
 * <ul>
 *   <li>Alunos, professores e cursos (CRUD);
 *   <li>Matrículas/inscrições e notas;
 *   <li>Relatórios/boletins e horários.
 * </ul>
 *
 * <p>As alterações são persistidas chamando {@link SchoolDataStore#save()}.</p>
 */
public final class SchoolService {
  private final SchoolDataStore store;
  private static final int SCHEDULE_SLOT_MINUTES = 30;
  private static final LocalTime SCHEDULE_START = LocalTime.of(8, 0);
  private static final LocalTime SCHEDULE_END = LocalTime.of(20, 0);

  public SchoolService(SchoolDataStore store) {
    this.store = store;
  }

  public List<Student> listStudents(String query) {
    String q = query == null ? "" : query.trim().toLowerCase();
    return store.load().students().values().stream()
        .filter(
            s ->
                q.isEmpty()
                    || s.fullName().toLowerCase().contains(q)
                    || s.email().toLowerCase().contains(q)
                    || s.phone().toLowerCase().contains(q))
        .sorted(Comparator.comparing(Student::fullName, String.CASE_INSENSITIVE_ORDER))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public int countStudents() {
    return store.load().students().size();
  }

  public Student createStudent(
      String firstName, String lastName, String email, String phone, LocalDate birthDate) {
    validateRequired(firstName, "Primeiro nome");
    validateRequired(lastName, "Ultimo nome");
    validateEmail(email);
    String id = Ids.newId("STU");
    Student student =
        new Student(id, firstName.trim(), lastName.trim(), safe(email), safe(phone), birthDate);
    SchoolData data = store.load();
    data.putStudent(student);
    store.save();
    return student;
  }

  public Student updateStudent(
      String id, String firstName, String lastName, String email, String phone, LocalDate birthDate) {
    Objects.requireNonNull(id);
    validateRequired(firstName, "Primeiro nome");
    validateRequired(lastName, "Ultimo nome");
    validateEmail(email);
    SchoolData data = store.load();
    if (!data.students().containsKey(id)) throw new ValidationException("Aluno nao encontrado.");
    Student updated =
        new Student(id, firstName.trim(), lastName.trim(), safe(email), safe(phone), birthDate);
    data.putStudent(updated);
    store.save();
    return updated;
  }

  public void deleteStudent(String id) {
    Objects.requireNonNull(id);
    SchoolData data = store.load();
    data.students().remove(id);
    data.enrollments().values().removeIf(e -> e.studentId().equals(id));
    store.save();
  }

  public List<Teacher> listTeachers(String query) {
    String q = query == null ? "" : query.trim().toLowerCase();
    return store.load().teachers().values().stream()
        .filter(
            t ->
                q.isEmpty()
                    || t.fullName().toLowerCase().contains(q)
                    || t.email().toLowerCase().contains(q)
                    || t.subjectArea().toLowerCase().contains(q))
        .sorted(Comparator.comparing(Teacher::fullName, String.CASE_INSENSITIVE_ORDER))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public int countTeachers() {
    return store.load().teachers().size();
  }

  public Teacher createTeacher(
      String firstName, String lastName, String email, String phone, String subjectArea) {
    validateRequired(firstName, "Primeiro nome");
    validateRequired(lastName, "Ultimo nome");
    validateEmail(email);
    String id = Ids.newId("TEA");
    Teacher teacher =
        new Teacher(
            id, firstName.trim(), lastName.trim(), safe(email), safe(phone), safe(subjectArea));
    SchoolData data = store.load();
    data.putTeacher(teacher);
    store.save();
    return teacher;
  }

  public Teacher updateTeacher(
      String id, String firstName, String lastName, String email, String phone, String subjectArea) {
    Objects.requireNonNull(id);
    validateRequired(firstName, "Primeiro nome");
    validateRequired(lastName, "Ultimo nome");
    validateEmail(email);
    SchoolData data = store.load();
    if (!data.teachers().containsKey(id)) throw new ValidationException("Professor nao encontrado.");
    Teacher updated =
        new Teacher(
            id, firstName.trim(), lastName.trim(), safe(email), safe(phone), safe(subjectArea));
    data.putTeacher(updated);
    store.save();
    return updated;
  }

  public void deleteTeacher(String id) {
    Objects.requireNonNull(id);
    SchoolData data = store.load();
    data.teachers().remove(id);
    store.save();
  }

  public List<Course> listCourses(String query) {
    String q = query == null ? "" : query.trim().toLowerCase();
    return store.load().courses().values().stream()
        .filter(
            c ->
                q.isEmpty()
                    || c.name().toLowerCase().contains(q)
                    || c.description().toLowerCase().contains(q))
        .sorted(Comparator.comparing(Course::name, String.CASE_INSENSITIVE_ORDER))
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public int countCourses() {
    return store.load().courses().size();
  }

  public Course createCourse(String name, String description, int workloadHours) {
    validateRequired(name, "Nome do curso");
    if (workloadHours < 0) throw new ValidationException("Carga horaria invalida.");
    String id = Ids.newId("CRS");
    Course course = new Course(id, name.trim(), safe(description), workloadHours);
    SchoolData data = store.load();
    data.putCourse(course);
    ensureCourseSchedule(data, course.id());
    store.save();
    return course;
  }

  public Course updateCourse(String id, String name, String description, int workloadHours) {
    Objects.requireNonNull(id);
    validateRequired(name, "Nome do curso");
    if (workloadHours < 0) throw new ValidationException("Carga horaria invalida.");
    SchoolData data = store.load();
    if (!data.courses().containsKey(id)) throw new ValidationException("Curso nao encontrado.");
    Course updated = new Course(id, name.trim(), safe(description), workloadHours);
    data.putCourse(updated);
    store.save();
    return updated;
  }

  public void deleteCourse(String id) {
    Objects.requireNonNull(id);
    SchoolData data = store.load();
    data.courses().remove(id);
    data.enrollments().values().removeIf(e -> e.courseId().equals(id));
    data.courseSessions().remove(id);
    store.save();
  }

  public List<Enrollment> listEnrollments() {
    return store.load().enrollments().values().stream()
        .sorted(Comparator.comparing(Enrollment::enrolledAt).reversed())
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public List<Enrollment> listEnrollmentsByStudent(String studentId) {
    if (studentId == null || studentId.isBlank()) return List.of();
    String id = studentId.trim();
    return store.load().enrollments().values().stream()
        .filter(e -> e.studentId().equals(id))
        .sorted(Comparator.comparing(Enrollment::enrolledAt).reversed())
        .collect(Collectors.toCollection(ArrayList::new));
  }

  public List<StudentScheduleRow> buildStudentSchedule(String studentId) {
    if (studentId == null || studentId.isBlank()) return List.of();
    SchoolData data = store.load();
    String id = studentId.trim();

    // Horário do aluno (grade Seg–Sex) gerado de forma determinística por aluno.
    // Ideia: cada aluno pode ter um horário "aleatório" diferente, mas estável entre execuções
    // (seed baseada no studentId + disciplinas ativas), para ficar mais realista.
    // Para o horário, usamos as disciplinas do aluno. Preferimos matrículas ativas (em curso),
    // mas se não houver, caímos para as mais recentes concluídas para o calendário não ficar vazio.
    Map<String, Enrollment> bestByCourse = new HashMap<>();
    for (Enrollment e : data.enrollments().values()) {
      if (!e.studentId().equals(id)) continue;
      if (e.status() == EnrollmentStatus.CANCELED) continue;
      bestByCourse.merge(
          e.courseId(),
          e,
          (a, b) -> preferForSchedule(a, b));
    }
    if (bestByCourse.isEmpty()) return List.of();

    List<String> courseIds = new ArrayList<>(bestByCourse.keySet());
    courseIds.sort(String.CASE_INSENSITIVE_ORDER);

    long seed = 1000L;
    seed = seed * 31 + id.hashCode();
    for (String c : courseIds) seed = seed * 31 + (c == null ? 0 : c.hashCode());
    Random rnd = new Random(seed);

    // Ocupação por "slot" de 1h (linha da grade): (dia, horaInicio).
    Set<String> occupied = new HashSet<>();
    // Limite: no máximo 3 disciplinas diferentes por dia (Seg–Sex).
    Map<DayOfWeek, Set<String>> coursesByDay = new java.util.EnumMap<>(DayOfWeek.class);
    coursesByDay.put(DayOfWeek.MONDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.TUESDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.WEDNESDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.THURSDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.FRIDAY, new HashSet<>());

    // Para distribuir melhor, embaralha a ordem de colocação das disciplinas.
    List<String> shuffled = new ArrayList<>(courseIds);
    Collections.shuffle(shuffled, rnd);

    List<StudentScheduleRow> rows = new ArrayList<>();
    for (String courseId : shuffled) {
      Course course = data.courses().get(courseId);
      String courseName = course == null ? courseId : course.name();

      // Nº de sessões por semana: usa o "template" do curso se existir; senão assume 2.
      List<CourseSession> template = data.courseSessions().get(courseId);
      int sessionsPerWeek = (template == null || template.isEmpty()) ? 2 : template.size();

      for (int i = 0; i < sessionsPerWeek; i++) {
        int minutes = pickSessionMinutes(rnd, course);
        ScheduleSlot slot = pickScheduleSlot(rnd, occupied, coursesByDay, courseId, minutes);
        if (slot == null) break;
        rows.add(new StudentScheduleRow(courseId, courseName, slot.day, slot.start, slot.end));
        markOccupied(occupied, slot);
        coursesByDay.computeIfAbsent(slot.day, __ -> new HashSet<>()).add(courseId);
      }
    }

    rows.sort(
        Comparator.comparing((StudentScheduleRow r) -> r.day().getValue())
            .thenComparing(StudentScheduleRow::start)
            .thenComparing(StudentScheduleRow::courseName, String.CASE_INSENSITIVE_ORDER));
    return rows;
  }

  private static Enrollment preferForSchedule(Enrollment a, Enrollment b) {
    // Preferir ACTIVE (aulas atuais) e, em empate, a matrícula mais recente.
    boolean aActive = a.status() == EnrollmentStatus.ACTIVE;
    boolean bActive = b.status() == EnrollmentStatus.ACTIVE;
    if (aActive && !bActive) return a;
    if (bActive && !aActive) return b;
    return a.enrolledAt().isAfter(b.enrolledAt()) ? a : b;
  }

  private static final class ScheduleSlot {
    final DayOfWeek day;
    final LocalTime start;
    final LocalTime end;

    private ScheduleSlot(DayOfWeek day, LocalTime start, LocalTime end) {
      this.day = day;
      this.start = start;
      this.end = end;
    }
  }

  private static void markOccupied(Set<String> occupied, ScheduleSlot slot) {
    for (LocalTime t = slot.start; t.isBefore(slot.end); t = t.plusMinutes(SCHEDULE_SLOT_MINUTES)) {
      occupied.add(slot.day.getValue() + "@" + t);
    }
  }

  private static boolean canPlace(Set<String> occupied, DayOfWeek day, LocalTime start, int minutes) {
    LocalTime end = start.plusMinutes(minutes);
    if (!end.isAfter(start)) return false;
    if (start.isBefore(SCHEDULE_START)) return false;
    if (end.isAfter(SCHEDULE_END)) return false;
    for (LocalTime t = start; t.isBefore(end); t = t.plusMinutes(SCHEDULE_SLOT_MINUTES)) {
      // Ocupação em blocos de 30 minutos.
      if (occupied.contains(day.getValue() + "@" + t)) return false;
    }
    return true;
  }

  private static ScheduleSlot pickScheduleSlot(Set<String> occupied, DayOfWeek day, LocalTime start, int minutes) {
    if (!canPlace(occupied, day, start, minutes)) return null;
    return new ScheduleSlot(day, start, start.plusMinutes(minutes));
  }

  private static ScheduleSlot pickScheduleSlot(
      Random rnd,
      Set<String> occupied,
      Map<DayOfWeek, Set<String>> coursesByDay,
      String courseId,
      int minutes) {
    DayOfWeek[] days = {
      DayOfWeek.MONDAY,
      DayOfWeek.TUESDAY,
      DayOfWeek.WEDNESDAY,
      DayOfWeek.THURSDAY,
      DayOfWeek.FRIDAY
    };

    // Inícios possíveis em blocos de 30 minutos (ex.: 08:30–10:30).
    // Evita 12:00/12:30/13:00/13:30 como início para simular intervalo de almoço.
    List<LocalTime> starts = new ArrayList<>();
    for (LocalTime cur = SCHEDULE_START; cur.isBefore(SCHEDULE_END); cur = cur.plusMinutes(SCHEDULE_SLOT_MINUTES)) {
      int h = cur.getHour();
      int m = cur.getMinute();
      boolean lunchStart = (h == 12 || h == 13);
      if (lunchStart) continue;
      // Último início permitido depende da duração.
      if (cur.plusMinutes(minutes).isAfter(SCHEDULE_END)) continue;
      starts.add(cur);
    }
    if (starts.isEmpty()) return null;

    List<Integer> candidates = new ArrayList<>(days.length * starts.size());
    for (int d = 0; d < days.length; d++) {
      for (int s = 0; s < starts.size(); s++) candidates.add(d * 1000 + s);
    }
    Collections.shuffle(candidates, rnd);

    for (int key : candidates) {
      DayOfWeek day = days[key / 1000];
      Set<String> dayCourses = coursesByDay == null ? Set.of() : coursesByDay.getOrDefault(day, Set.of());
      boolean alreadyThisCourse = courseId != null && dayCourses.contains(courseId);
      // No máximo 3 disciplinas diferentes por dia.
      if (!alreadyThisCourse && dayCourses.size() >= 3) continue;
      LocalTime start = starts.get(key % 1000);
      ScheduleSlot slot = pickScheduleSlot(occupied, day, start, minutes);
      if (slot != null) return slot;
    }

    return null;
  }

  private static int pickSessionMinutes(Random rnd, Course course) {
    // Mantém múltiplos de 30m para encaixar na grade 30m.
    // Dá um pouco de variedade (90/120/150/180/210) para parecer mais "escolar".
    int workload = course == null ? 0 : course.workloadHours();

    int[] options;
    if (workload >= 90) {
      options = new int[] {120, 150, 180, 210};
    } else if (workload >= 60) {
      options = new int[] {90, 120, 150};
    } else {
      options = new int[] {90, 120};
    }

    return options[rnd.nextInt(options.length)];
  }

  public StudentReport buildStudentReport(String studentId) {
    List<Enrollment> enrollments = listEnrollmentsByStudent(studentId);

    // One row per course (disciplina). Prefer the most recent graded enrollment if any.
    Map<String, Enrollment> bestByCourse = new HashMap<>();
    Map<String, Enrollment> latestByCourse = new HashMap<>();
    for (Enrollment e : enrollments) {
      latestByCourse.merge(
          e.courseId(),
          e,
          (a, b) -> a.enrolledAt().isAfter(b.enrolledAt()) ? a : b);

      if (e.grade().isPresent()) {
        bestByCourse.merge(
            e.courseId(),
            e,
            (a, b) -> a.enrolledAt().isAfter(b.enrolledAt()) ? a : b);
      }
    }

    List<StudentReportRow> rows = new ArrayList<>();
    for (Map.Entry<String, Enrollment> entry : latestByCourse.entrySet()) {
      String courseId = entry.getKey();
      Enrollment chosen = bestByCourse.getOrDefault(courseId, entry.getValue());
      Course course = store.load().courses().get(courseId);
      String courseName = course == null ? courseId : course.name();
      int hours = course == null ? 0 : course.workloadHours();
      Double grade = chosen.grade().isPresent() ? chosen.grade().getAsDouble() : null;
      rows.add(new StudentReportRow(courseId, courseName, hours, chosen.status(), grade, chosen.enrolledAt()));
    }
    rows.sort(Comparator.comparing(StudentReportRow::courseName, String.CASE_INSENSITIVE_ORDER));

    int total = rows.size();
    int completed = 0;
    int graded = 0;
    int passed = 0;
    double sum = 0;
    double wsum = 0;
    int whours = 0;
    for (StudentReportRow r : rows) {
      if (r.status() == EnrollmentStatus.COMPLETED) completed++;
      if (r.grade() != null) {
        graded++;
        sum += r.grade();
        if (r.grade() >= 10.0) passed++;
        if (r.workloadHours() > 0) {
          wsum += r.grade() * r.workloadHours();
          whours += r.workloadHours();
        }
      }
    }
    Double avg = graded == 0 ? null : (sum / graded);
    Double wavg = (graded == 0 || whours == 0) ? null : (wsum / whours);
    return new StudentReport(rows, total, completed, graded, passed, avg, wavg);
  }

  public int countActiveEnrollments() {
    return (int)
        store.load().enrollments().values().stream()
            .filter(e -> e.status() == EnrollmentStatus.ACTIVE)
            .count();
  }

  public Enrollment enroll(String studentId, String courseId) {
    validateRequired(studentId, "Aluno");
    validateRequired(courseId, "Curso");
    SchoolData data = store.load();
    if (!data.students().containsKey(studentId)) throw new ValidationException("Aluno nao encontrado.");
    if (!data.courses().containsKey(courseId)) throw new ValidationException("Curso nao encontrado.");
    boolean exists =
        data.enrollments().values().stream()
            .anyMatch(
                e ->
                    e.studentId().equals(studentId)
                        && e.courseId().equals(courseId)
                        && e.status() == EnrollmentStatus.ACTIVE);
    if (exists) throw new ValidationException("Este aluno ja esta matriculado neste curso.");
    Enrollment enrollment =
        new Enrollment(
            Ids.newId("ENR"), studentId, courseId, Instant.now(), EnrollmentStatus.ACTIVE, null);
    data.putEnrollment(enrollment);
    store.save();
    return enrollment;
  }

  public Enrollment setEnrollmentStatus(String enrollmentId, EnrollmentStatus status) {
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

  public Enrollment setEnrollmentGrade(String enrollmentId, Double grade) {
    Objects.requireNonNull(enrollmentId);
    if (grade != null && (grade < 0 || grade > 20)) throw new ValidationException("Nota deve ser entre 0 e 20.");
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

  public Optional<Student> findStudent(String id) {
    if (id == null) return Optional.empty();
    return Optional.ofNullable(store.load().students().get(id));
  }

  public Optional<Course> findCourse(String id) {
    if (id == null) return Optional.empty();
    return Optional.ofNullable(store.load().courses().get(id));
  }

  private static void validateRequired(String value, String field) {
    if (value == null || value.isBlank()) throw new ValidationException(field + " e obrigatorio.");
  }

  private static void validateEmail(String email) {
    if (email == null || email.isBlank()) return;
    String e = email.trim();
    if (!e.contains("@") || e.startsWith("@") || e.endsWith("@")) {
      throw new ValidationException("Email invalido.");
    }
  }

  private static String safe(String v) {
    return v == null ? "" : v.trim();
  }

  private static void ensureCourseSchedule(SchoolData data, String courseId) {
    List<CourseSession> current = data.courseSessions().get(courseId);
    if (current != null && !current.isEmpty()) return;
    data.putCourseSessions(courseId, DefaultSchedules.buildForCourse(courseId));
  }
}
