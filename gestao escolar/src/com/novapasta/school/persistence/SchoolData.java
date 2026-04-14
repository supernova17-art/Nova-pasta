package com.novapasta.school.persistence;

import com.novapasta.school.model.Course;
import com.novapasta.school.model.CourseSession;
import com.novapasta.school.model.Enrollment;
import com.novapasta.school.model.Student;
import com.novapasta.school.model.Teacher;
import com.novapasta.school.model.User;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * "Snapshot" dos dados da escola em memória.
 *
 * <p>Esta classe é a unidade de persistência: o {@link SchoolDataStore} serializa uma instância para disco.
 * Contém mapas por id/username e listas auxiliares (ex.: sessões/horários de cursos).</p>
 */
public final class SchoolData implements Serializable {
  @Serial private static final long serialVersionUID = 1L;

  private final Map<String, Student> students = new LinkedHashMap<>();
  private final Map<String, Teacher> teachers = new LinkedHashMap<>();
  private final Map<String, Course> courses = new LinkedHashMap<>();
  private final Map<String, Enrollment> enrollments = new LinkedHashMap<>();
  private final Map<String, User> users = new LinkedHashMap<>();
  private Map<String, List<CourseSession>> courseSessions = new LinkedHashMap<>();

  public Map<String, Student> students() {
    return students;
  }

  public Map<String, Teacher> teachers() {
    return teachers;
  }

  public Map<String, Course> courses() {
    return courses;
  }

  public Map<String, Enrollment> enrollments() {
    return enrollments;
  }

  public Map<String, User> users() {
    return users;
  }

  public Map<String, List<CourseSession>> courseSessions() {
    if (courseSessions == null) courseSessions = new LinkedHashMap<>();
    return courseSessions;
  }

  public void putStudent(Student student) {
    students.put(Objects.requireNonNull(student).id(), student);
  }

  public void putTeacher(Teacher teacher) {
    teachers.put(Objects.requireNonNull(teacher).id(), teacher);
  }

  public void putCourse(Course course) {
    courses.put(Objects.requireNonNull(course).id(), course);
  }

  public void putEnrollment(Enrollment enrollment) {
    enrollments.put(Objects.requireNonNull(enrollment).id(), enrollment);
  }

  public void putUser(User user) {
    users.put(Objects.requireNonNull(user).username(), user);
  }

  public void putCourseSessions(String courseId, List<CourseSession> sessions) {
    Objects.requireNonNull(courseId);
    courseSessions()
        .put(courseId, new ArrayList<>(Objects.requireNonNullElse(sessions, List.of())));
  }
}
