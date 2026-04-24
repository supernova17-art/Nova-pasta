package school.service;

import school.model.Course;
import school.model.CourseSession;
import school.model.Enrollment;
import school.model.EnrollmentStatus;
import school.persistence.SchoolData;
import school.persistence.SchoolDataStore;
import school.service.schedule.StudentScheduleRow;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Constroi um horario semanal para um aluno.
 *
 * <p>A logica foi extraida do facade para separar um algoritmo "pesado" numa
 * classe coesa, mais facil de testar e explicar.</p>
 */
final class StudentScheduleService {
  private static final int SLOT_MINUTES = 30;
  private static final LocalTime SCHEDULE_START = LocalTime.of(8, 0);
  private static final LocalTime SCHEDULE_END = LocalTime.of(20, 0);

  private final SchoolDataStore store;

  StudentScheduleService(SchoolDataStore store) {
    this.store = Objects.requireNonNull(store);
  }

  List<StudentScheduleRow> buildForStudent(String studentId) {
    if (studentId == null || studentId.isBlank()) return List.of();
    String normalizedStudentId = studentId.trim();
    SchoolData data = store.load();

    // Seleciona a matricula "mais relevante" por curso para o horario.
    Map<String, Enrollment> bestByCourse = new HashMap<>();
    for (Enrollment enrollment : data.enrollments().values()) {
      if (!enrollment.studentId().equals(normalizedStudentId)) continue;
      if (enrollment.status() == EnrollmentStatus.CANCELED) continue;
      bestByCourse.merge(enrollment.courseId(), enrollment, StudentScheduleService::preferForSchedule);
    }
    if (bestByCourse.isEmpty()) return List.of();

    List<String> sortedCourseIds = new ArrayList<>(bestByCourse.keySet());
    sortedCourseIds.sort(String.CASE_INSENSITIVE_ORDER);
    Random random = new Random(buildDeterministicSeed(normalizedStudentId, sortedCourseIds));

    // O mapa controla quantas disciplinas diferentes existem por dia.
    Map<DayOfWeek, Set<String>> coursesByDay = new EnumMap<>(DayOfWeek.class);
    coursesByDay.put(DayOfWeek.MONDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.TUESDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.WEDNESDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.THURSDAY, new HashSet<>());
    coursesByDay.put(DayOfWeek.FRIDAY, new HashSet<>());

    List<String> shuffledCourseIds = new ArrayList<>(sortedCourseIds);
    Collections.shuffle(shuffledCourseIds, random);

    Set<String> occupiedSlots = new HashSet<>();
    List<StudentScheduleRow> rows = new ArrayList<>();
    for (String courseId : shuffledCourseIds) {
      Course course = data.courses().get(courseId);
      String courseName = course == null ? courseId : course.name();
      int sessionsPerWeek = resolveSessionsPerWeek(data, courseId);

      for (int sessionIndex = 0; sessionIndex < sessionsPerWeek; sessionIndex++) {
        int minutes = pickSessionMinutes(random, course);
        ScheduleSlot slot = pickScheduleSlot(random, occupiedSlots, coursesByDay, courseId, minutes);
        if (slot == null) break;
        rows.add(new StudentScheduleRow(courseId, courseName, slot.day, slot.start, slot.end));
        markOccupied(occupiedSlots, slot);
        coursesByDay.computeIfAbsent(slot.day, __ -> new HashSet<>()).add(courseId);
      }
    }

    rows.sort(
        Comparator.comparing((StudentScheduleRow row) -> row.day().getValue())
            .thenComparing(StudentScheduleRow::start)
            .thenComparing(StudentScheduleRow::courseName, String.CASE_INSENSITIVE_ORDER));
    return rows;
  }

  private static long buildDeterministicSeed(String studentId, List<String> sortedCourseIds) {
    long seed = 1000L;
    seed = seed * 31 + studentId.hashCode();
    for (String courseId : sortedCourseIds) {
      seed = seed * 31 + (courseId == null ? 0 : courseId.hashCode());
    }
    return seed;
  }

  private static int resolveSessionsPerWeek(SchoolData data, String courseId) {
    List<CourseSession> template = data.courseSessions().get(courseId);
    return (template == null || template.isEmpty()) ? 2 : template.size();
  }

  private static Enrollment preferForSchedule(Enrollment a, Enrollment b) {
    boolean aActive = a.status() == EnrollmentStatus.ACTIVE;
    boolean bActive = b.status() == EnrollmentStatus.ACTIVE;
    if (aActive && !bActive) return a;
    if (bActive && !aActive) return b;
    return a.enrolledAt().isAfter(b.enrolledAt()) ? a : b;
  }

  private static void markOccupied(Set<String> occupied, ScheduleSlot slot) {
    for (LocalTime time = slot.start; time.isBefore(slot.end); time = time.plusMinutes(SLOT_MINUTES)) {
      occupied.add(slot.day.getValue() + "@" + time);
    }
  }

  private static boolean canPlace(Set<String> occupied, DayOfWeek day, LocalTime start, int minutes) {
    LocalTime end = start.plusMinutes(minutes);
    if (!end.isAfter(start)) return false;
    if (start.isBefore(SCHEDULE_START)) return false;
    if (end.isAfter(SCHEDULE_END)) return false;

    for (LocalTime time = start; time.isBefore(end); time = time.plusMinutes(SLOT_MINUTES)) {
      if (occupied.contains(day.getValue() + "@" + time)) return false;
    }
    return true;
  }

  private static ScheduleSlot pickScheduleSlot(Set<String> occupied, DayOfWeek day, LocalTime start, int minutes) {
    if (!canPlace(occupied, day, start, minutes)) return null;
    return new ScheduleSlot(day, start, start.plusMinutes(minutes));
  }

  private static ScheduleSlot pickScheduleSlot(
      Random random,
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

    List<LocalTime> starts = new ArrayList<>();
    for (LocalTime current = SCHEDULE_START; current.isBefore(SCHEDULE_END); current = current.plusMinutes(SLOT_MINUTES)) {
      int hour = current.getHour();
      boolean lunchStart = (hour == 12 || hour == 13);
      if (lunchStart) continue;
      if (current.plusMinutes(minutes).isAfter(SCHEDULE_END)) continue;
      starts.add(current);
    }
    if (starts.isEmpty()) return null;

    List<Integer> candidates = new ArrayList<>(days.length * starts.size());
    for (int dayIndex = 0; dayIndex < days.length; dayIndex++) {
      for (int startIndex = 0; startIndex < starts.size(); startIndex++) {
        candidates.add(dayIndex * 1000 + startIndex);
      }
    }
    Collections.shuffle(candidates, random);

    for (int key : candidates) {
      DayOfWeek day = days[key / 1000];
      Set<String> dayCourses = coursesByDay == null ? Set.of() : coursesByDay.getOrDefault(day, Set.of());
      boolean alreadyPlacedThisCourse = courseId != null && dayCourses.contains(courseId);
      if (!alreadyPlacedThisCourse && dayCourses.size() >= 3) continue;

      LocalTime start = starts.get(key % 1000);
      ScheduleSlot slot = pickScheduleSlot(occupied, day, start, minutes);
      if (slot != null) return slot;
    }
    return null;
  }

  private static int pickSessionMinutes(Random random, Course course) {
    int workload = course == null ? 0 : course.workloadHours();
    int[] options;
    if (workload >= 90) {
      options = new int[] {120, 150, 180, 210};
    } else if (workload >= 60) {
      options = new int[] {90, 120, 150};
    } else {
      options = new int[] {90, 120};
    }
    return options[random.nextInt(options.length)];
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
}

