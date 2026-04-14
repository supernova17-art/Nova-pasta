package com.novapasta.school.service.report;

import java.util.List;

/**
 * Resultado agregado de um relatório do aluno.
 *
 * <p>DTO imutável usado pela UI para mostrar estatísticas e médias.</p>
 */
public record StudentReport(
    List<StudentReportRow> rows,
    int totalCourses,
    int completedCourses,
    int gradedCourses,
    int passedCourses,
    Double average,
    Double weightedAverage) {}
