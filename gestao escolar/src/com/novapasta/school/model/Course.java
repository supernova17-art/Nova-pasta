package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Entidade de domínio que representa um curso/cadeira.
 *
 * <p>É imutável e {@link Serializable} para ser guardada em disco via {@code SchoolDataStore}.
 * O identificador ({@code id}) é gerado na camada de serviço.</p>
 */
public final class Course implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  private final String id;
  private final String name;
  private final String description;
  private final int workloadHours;

  public Course(String id, String name, String description, int workloadHours) {
    this.id = Objects.requireNonNull(id);
    this.name = Objects.requireNonNull(name);
    this.description = Objects.requireNonNullElse(description, "");
    this.workloadHours = workloadHours;
  }

  public String id() {
    return id;
  }

  public String name() {
    return name;
  }

  public String description() {
    return description;
  }

  public int workloadHours() {
    return workloadHours;
  }
}
