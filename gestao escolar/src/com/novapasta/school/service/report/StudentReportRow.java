package com.novapasta.school.service.report;

import com.novapasta.school.model.EnrollmentStatus;

import java.time.Instant;

/**
 * Linha de detalhe do relatório do aluno (por curso).
 *
 * <p>Inclui o estado da matrícula e (quando aplicável) a nota.</p>
 */
public record StudentReportRow(
    String courseId,
    String courseName,
    int workloadHours,
    EnrollmentStatus status,
    Double grade,
    Instant date) {}
