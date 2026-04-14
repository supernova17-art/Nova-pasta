package com.novapasta.school.util;

import com.novapasta.school.model.CourseSession;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Gera horários "default" determinísticos para um curso.
 *
 * <p>Usado na criação de dados de demonstração: dado o {@code courseId}, escolhe dois blocos/slots
 * previsíveis (baseado em {@code hashCode}) para que o mesmo curso tenha sempre o mesmo horário.</p>
 */
public final class DefaultSchedules {
  private DefaultSchedules() {}

  public static List<CourseSession> buildForCourse(String courseId) {
    if (courseId == null || courseId.isBlank()) return List.of();

    List<Slot> slots = defaultSlots();
    int raw = courseId.hashCode();
    int h = raw == Integer.MIN_VALUE ? 0 : Math.abs(raw);
    int first = h % slots.size();
    int second = (h / slots.size() + 7) % slots.size();
    if (second == first) second = (second + 3) % slots.size();

    Slot a = slots.get(first);
    Slot b = slots.get(second);
    return List.of(
        // Aulas de 2h para ficar mais parecido com um horário escolar "normal" (ex.: 09:00–11:00).
        new CourseSession(a.day, a.start, a.start.plusMinutes(120)),
        new CourseSession(b.day, b.start, b.start.plusMinutes(120)));
  }

  private static List<Slot> defaultSlots() {
    DayOfWeek[] days = {
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY
    };
    LocalTime[] hours = {
        LocalTime.of(8, 0),
        LocalTime.of(9, 0),
        LocalTime.of(10, 0),
        LocalTime.of(11, 0),
        LocalTime.of(14, 0),
        LocalTime.of(15, 0),
        LocalTime.of(16, 0),
        LocalTime.of(17, 0)
    };

    List<Slot> slots = new ArrayList<>(days.length * hours.length);
    for (DayOfWeek d : days) {
      for (LocalTime h : hours) {
        slots.add(new Slot(d, h));
      }
    }
    return slots;
  }

  private record Slot(DayOfWeek day, LocalTime start) {}
}
