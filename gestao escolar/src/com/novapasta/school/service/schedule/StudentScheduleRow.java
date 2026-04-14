package com.novapasta.school.service.schedule;

import java.time.DayOfWeek;
import java.time.LocalTime;

/** Linha do horário do aluno, preparada para consumo pela UI (tabela/diálogo). */
public record StudentScheduleRow(
    String courseId, String courseName, DayOfWeek day, LocalTime start, LocalTime end) {}
