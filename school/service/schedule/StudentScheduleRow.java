package school.service.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** Linha do horÃ¡rio do aluno, preparada para consumo pela UI (tabela/diÃ¡logo). */
public record StudentScheduleRow(
    String courseId, String courseName, DayOfWeek day, LocalTime start, LocalTime end) {}

