package school.model;

import java.io.Serial;
import java.io.Serializable;

/** Estados possÃ­veis de uma matrÃ­cula ({@link Enrollment}). */
public enum EnrollmentStatus implements Serializable {
  ACTIVE,
  COMPLETED,
  CANCELED
}

