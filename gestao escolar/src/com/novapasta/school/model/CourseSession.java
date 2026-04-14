package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

/**
 * Um bloco/horário de aula de um curso (dia da semana + início/fim).
 *
 * <p>Usado para construir horários de cursos e para o horário do aluno.</p>
 */
public final class CourseSession implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  private final DayOfWeek day;
  private final LocalTime start;
  private final LocalTime end;

  public CourseSession(DayOfWeek day, LocalTime start, LocalTime end) {
    this.day = Objects.requireNonNull(day);
    this.start = Objects.requireNonNull(start);
    this.end = Objects.requireNonNull(end);
    if (!end.isAfter(start)) throw new IllegalArgumentException("Fim deve ser depois do inicio.");
  }

  public DayOfWeek day() {
    return day;
  }

  public LocalTime start() {
    return start;
  }

  public LocalTime end() {
    return end;
  }
}
