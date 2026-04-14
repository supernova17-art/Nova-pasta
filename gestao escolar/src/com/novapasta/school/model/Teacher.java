package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Entidade de domínio que representa um professor.
 *
 * <p>Imutável e {@link Serializable}. Inclui uma área/disciplina ({@code subjectArea}) para filtros na UI.</p>
 */
public final class Teacher implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  private final String id;
  private final String firstName;
  private final String lastName;
  private final String email;
  private final String phone;
  private final String subjectArea;

  public Teacher(
      String id,
      String firstName,
      String lastName,
      String email,
      String phone,
      String subjectArea) {
    this.id = Objects.requireNonNull(id);
    this.firstName = Objects.requireNonNull(firstName);
    this.lastName = Objects.requireNonNull(lastName);
    this.email = Objects.requireNonNullElse(email, "");
    this.phone = Objects.requireNonNullElse(phone, "");
    this.subjectArea = Objects.requireNonNullElse(subjectArea, "");
  }

  public String id() {
    return id;
  }

  public String firstName() {
    return firstName;
  }

  public String lastName() {
    return lastName;
  }

  public String fullName() {
    return (firstName + " " + lastName).trim();
  }

  public String email() {
    return email;
  }

  public String phone() {
    return phone;
  }

  public String subjectArea() {
    return subjectArea;
  }
}
