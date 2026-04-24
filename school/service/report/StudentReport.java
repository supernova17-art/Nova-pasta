package school.service.report;

import java.util.List;

/**
 * Resultado agregado de um relatÃ³rio do aluno.
 *
 * <p>DTO imutÃ¡vel usado pela UI para mostrar estatÃ­sticas e mÃ©dias.</p>
 */
public record StudentReport(
    List<StudentReportRow> rows,
    int totalCourses,
    int completedCourses,
    int gradedCourses,
    int passedCourses,
    Double average,
    Double weightedAverage) {}

