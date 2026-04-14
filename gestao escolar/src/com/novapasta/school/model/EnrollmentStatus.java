package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;

/** Estados possíveis de uma matrícula ({@link Enrollment}). */
public enum EnrollmentStatus implements Serializable {
  ACTIVE,
  COMPLETED,
  CANCELED
}
