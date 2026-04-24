package school.service;

import school.model.Course;
import school.model.Enrollment;
import school.model.EnrollmentStatus;
import school.model.Student;
import school.model.Teacher;
import school.persistence.SchoolDataStore;
import school.service.report.StudentReport;
import school.service.schedule.StudentScheduleRow;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Fachada da camada de dominio escolar.
 *
 * <p>Esta classe manteve a API publica usada pela UI, mas agora delega em
 * servicos especializados. Assim aplicamos composicao e responsabilidade unica
 * sem quebrar funcionalidades existentes.</p>
 */
public final class SchoolService {
  private final StudentCrudService studentService;
  private final TeacherCrudService teacherService;
  private final CourseCrudService courseService;
  private final EnrollmentManagementService enrollmentService;
  private final StudentScheduleService scheduleService;
  private final StudentReportService reportService;

  public SchoolService(SchoolDataStore store) {
    Objects.requireNonNull(store);
    this.studentService = new StudentCrudService(store);
    this.teacherService = new TeacherCrudService(store);
    this.courseService = new CourseCrudService(store);
    this.enrollmentService = new EnrollmentManagementService(store);
    this.scheduleService = new StudentScheduleService(store);
    this.reportService = new StudentReportService(store, enrollmentService);
  }

  public List<Student> listStudents(String query) {
    return studentService.list(query);
  }

  public int countStudents() {
    return studentService.count();
  }

  public Student createStudent(
      String firstName, String lastName, String email, String phone, LocalDate birthDate) {
    return studentService.create(firstName, lastName, email, phone, birthDate);
  }

  public Student updateStudent(
      String id, String firstName, String lastName, String email, String phone, LocalDate birthDate) {
    return studentService.update(id, firstName, lastName, email, phone, birthDate);
  }

  public void deleteStudent(String id) {
    studentService.delete(id);
  }

  public List<Teacher> listTeachers(String query) {
    return teacherService.list(query);
  }

  public int countTeachers() {
    return teacherService.count();
  }

  public Teacher createTeacher(
      String firstName, String lastName, String email, String phone, String subjectArea) {
    return teacherService.create(firstName, lastName, email, phone, subjectArea);
  }

  public Teacher updateTeacher(
      String id, String firstName, String lastName, String email, String phone, String subjectArea) {
    return teacherService.update(id, firstName, lastName, email, phone, subjectArea);
  }

  public void deleteTeacher(String id) {
    teacherService.delete(id);
  }

  public List<Course> listCourses(String query) {
    return courseService.list(query);
  }

  public int countCourses() {
    return courseService.count();
  }

  public Course createCourse(String name, String description, int workloadHours) {
    return courseService.create(name, description, workloadHours);
  }

  public Course updateCourse(String id, String name, String description, int workloadHours) {
    return courseService.update(id, name, description, workloadHours);
  }

  public void deleteCourse(String id) {
    courseService.delete(id);
  }

  public List<Enrollment> listEnrollments() {
    return enrollmentService.listAll();
  }

  public List<Enrollment> listEnrollmentsByStudent(String studentId) {
    return enrollmentService.listByStudent(studentId);
  }

  public List<StudentScheduleRow> buildStudentSchedule(String studentId) {
    return scheduleService.buildForStudent(studentId);
  }

  public StudentReport buildStudentReport(String studentId) {
    return reportService.buildForStudent(studentId);
  }

  public int countActiveEnrollments() {
    return enrollmentService.countActive();
  }

  public Enrollment enroll(String studentId, String courseId) {
    return enrollmentService.enroll(studentId, courseId);
  }

  public Enrollment setEnrollmentStatus(String enrollmentId, EnrollmentStatus status) {
    return enrollmentService.updateStatus(enrollmentId, status);
  }

  public Enrollment setEnrollmentGrade(String enrollmentId, Double grade) {
    return enrollmentService.updateGrade(enrollmentId, grade);
  }

  public Optional<Student> findStudent(String id) {
    return studentService.findById(id);
  }

  public Optional<Course> findCourse(String id) {
    return courseService.findById(id);
  }
}

