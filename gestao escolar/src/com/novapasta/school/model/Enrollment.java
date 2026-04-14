package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.OptionalDouble;

/**
 * Matrícula de um aluno num curso.
 *
 * <p>Guarda o aluno ({@code studentId}), o curso ({@code courseId}), a data de inscrição,
 * o estado ({@link EnrollmentStatus}) e uma nota opcional.</p>
 */
public final class Enrollment implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  private final String id;
  private final String studentId;
  private final String courseId;
  private final Instant enrolledAt;
  private final EnrollmentStatus status;
  private final Double grade;

  public Enrollment(
      String id,
      String studentId,
      String courseId,
      Instant enrolledAt,
      EnrollmentStatus status,
      Double grade) {
    this.id = Objects.requireNonNull(id);
    this.studentId = Objects.requireNonNull(studentId);
    this.courseId = Objects.requireNonNull(courseId);
    this.enrolledAt = Objects.requireNonNull(enrolledAt);
    this.status = Objects.requireNonNull(status);
    this.grade = grade;
  }

  public String id() {
    return id;
  }

  public String studentId() {
    return studentId;
  }

  public String courseId() {
    return courseId;
  }

  public Instant enrolledAt() {
    return enrolledAt;
  }

  public EnrollmentStatus status() {
    return status;
  }

  public OptionalDouble grade() {
    return grade == null ? OptionalDouble.empty() : OptionalDouble.of(grade);
  }

  public Double gradeOrNull() {
    return grade;
  }
}
