package school.service.report;

import school.model.EnrollmentStatus;

import java.time.Instant;

/**
 * Linha de detalhe do relatÃ³rio do aluno (por curso).
 *
 * <p>Inclui o estado da matrÃ­cula e (quando aplicÃ¡vel) a nota.</p>
 */
public record StudentReportRow(
    String courseId,
    String courseName,
    int workloadHours,
    EnrollmentStatus status,
    Double grade,
    Instant date) {}

