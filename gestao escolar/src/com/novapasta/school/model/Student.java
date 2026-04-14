package com.novapasta.school.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidade de domínio que representa um aluno.
 *
 * <p>Imutável e {@link Serializable} para persistência em {@code data/school.dat}.</p>
 */
public final class Student implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  private final String id;
  private final String firstName;
  private final String lastName;
  private final String email;
  private final String phone;
  private final LocalDate birthDate;

  public Student(
      String id,
      String firstName,
      String lastName,
      String email,
      String phone,
      LocalDate birthDate) {
    this.id = Objects.requireNonNull(id);
    this.firstName = Objects.requireNonNull(firstName);
    this.lastName = Objects.requireNonNull(lastName);
    this.email = Objects.requireNonNullElse(email, "");
    this.phone = Objects.requireNonNullElse(phone, "");
    this.birthDate = birthDate;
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

  public LocalDate birthDate() {
    return birthDate;
  }
}
