package school.persistence;

import school.model.Course;
import school.model.CourseSession;
import school.model.Enrollment;
import school.model.EnrollmentStatus;
import school.model.Student;
import school.model.Teacher;
import school.model.Role;
import school.model.User;
import school.util.DefaultSchedules;
import school.util.Ids;
import school.util.PasswordHasher;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * PersistÃªncia simples baseada em serializaÃ§Ã£o Java.
 *
 * <p>Responsabilidades:
 *
 * <ul>
 *   <li>Carregar/guardar {@link SchoolData} em {@code data/school.dat};
 *   <li>Manter cache em memÃ³ria ({@code cached});
 *   <li>Garantir utilizador {@code admin} e gerar dados de demonstraÃ§Ã£o quando o ficheiro estÃ¡ vazio.
 * </ul>
 */
public final class SchoolDataStore {
  private final Path file;
  private SchoolData cached;

  // Quantidades alvo para o "seed" de dados de demonstraÃ§Ã£o.
  // Estes valores sÃ£o aplicados apenas quando o ficheiro estÃ¡ vazio/tem poucos registos.
  private static final int DEFAULT_SEED_STUDENTS = 229;
  private static final int DEFAULT_SEED_TEACHERS = 28;
  private static final int DEFAULT_SEED_COURSES = 14;
  private static final int DEFAULT_SEED_ENROLLMENTS = 200;
  private static final int DEFAULT_SEED_GRADED_ENROLLMENTS = 80;
  private static final int MIN_GRADED_COURSES_PER_STUDENT = 7;

  /**
   * Cria um {@code SchoolDataStore} apontando para um ficheiro onde os dados serÃ£o guardados.
   *
   * <p>Exemplo tÃ­pico: {@code data/school.dat}.</p>
   */
  public SchoolDataStore(Path file) {
    this.file = file;
  }

  /**
   * Carrega os dados (com cache) e garante o estado mÃ­nimo do sistema.
   *
   * <p>Fluxo:
   *
   * <ol>
   *   <li>Se jÃ¡ existir cache, devolve-o;
   *   <li>Tenta ler do disco; se falhar, comeÃ§a vazio;
   *   <li>Garante utilizador {@code admin};
   *   <li>Se necessÃ¡rio, gera dados de demonstraÃ§Ã£o (alunos/professores/cursos/matrÃ­culas/notas).
   * </ol>
   *
   * <p>O mÃ©todo Ã© {@code synchronized} para manter consistÃªncia do cache/ficheiro caso seja chamado
   * por mais do que uma thread (a aplicaÃ§Ã£o Ã© Swing, mas Ã© uma proteÃ§Ã£o simples).</p>
   */
  public synchronized SchoolData load() {
    if (cached != null) return cached;
    cached = readFromDisk();

    // "Garantias" mÃ­nimas e dados de demonstraÃ§Ã£o para facilitar o arranque/estudo.
    ensureDefaultAdmin(cached);
    ensureSeedStudents(cached, DEFAULT_SEED_STUDENTS);
    ensureSeedTeachers(cached, DEFAULT_SEED_TEACHERS);
    ensureSeedCourses(cached, DEFAULT_SEED_COURSES);
    ensureSeedCourseSchedules(cached);
    ensureSeedEnrollments(cached, DEFAULT_SEED_ENROLLMENTS);
    ensureSeedGrades(cached, DEFAULT_SEED_GRADED_ENROLLMENTS);
    ensureSeedBoletins(cached, MIN_GRADED_COURSES_PER_STUDENT);
    return cached;
  }

  /** Guarda o estado atual do cache em disco (se jÃ¡ tiver sido carregado). */
  public synchronized void save() {
    if (cached == null) return;
    writeToDisk(cached);
  }

  /**
   * Guarda uma instÃ¢ncia especÃ­fica e atualiza o cache.
   *
   * <p>Usado quando a camada de serviÃ§o altera o {@link SchoolData} e quer persistir imediatamente.</p>
   */
  public synchronized void save(SchoolData data) {
    cached = data;
    writeToDisk(data);
  }

  /**
   * Tenta ler o ficheiro de dados.
   *
   * <p>Se o ficheiro nÃ£o existir ou houver erro de leitura/compatibilidade, devolve um {@link SchoolData}
   * novo (vazio). Isto torna o arranque resiliente, mas pode "resetar" dados se o ficheiro estiver corrompido.</p>
   */
  private SchoolData readFromDisk() {
    if (!Files.exists(file)) return new SchoolData();
    try (InputStream in = Files.newInputStream(file);
        ObjectInputStream ois = new ObjectInputStream(in)) {
      Object obj = ois.readObject();
      if (obj instanceof SchoolData data) return data;
      return new SchoolData();
    } catch (Exception ignored) {
      return new SchoolData();
    }
  }

  /**
   * Escreve os dados para disco via {@link ObjectOutputStream}.
   *
   * <p>Erros de IO sÃ£o apenas impressos no stdout/stderr; a aplicaÃ§Ã£o continua a correr.</p>
   */
  private void writeToDisk(SchoolData data) {
    try {
      Files.createDirectories(file.getParent());
      try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(file))) {
        oos.writeObject(data);
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  /**
   * Garante que existe um utilizador {@code admin}.
   *
   * <p>Ã‰ usado pelo login padrÃ£o e tambÃ©m como "porta de entrada" para a gestÃ£o de utilizadores.</p>
   */
  private void ensureDefaultAdmin(SchoolData data) {
    if (data.users().containsKey("admin")) return;
    PasswordHasher.Hash hash = PasswordHasher.hash("admin".toCharArray());
    data.putUser(new User("admin", hash.hashBase64(), hash.saltBase64(), Role.ADMIN));
    save(data);
  }

  /** Gera alunos de demonstraÃ§Ã£o atÃ© atingir {@code targetCount}. */
  private void ensureSeedStudents(SchoolData data, int targetCount) {
    if (targetCount <= 0) return;
    int current = data.students().size();
    if (current >= targetCount) return;

    String[] firstNames = {
        "Ana","Beatriz","Carla","Daniela","Eduarda","Fatima","Ines","Joana","Leonor","Maria",
        "Rita","Sara","Sofia","Teresa","Vera","Bruno","Carlos","Diogo","Eduardo","Filipe",
        "Goncalo","Hugo","Joao","Luis","Miguel","Nuno","Pedro","Rafael","Rodrigo","Tiago"
    };
    String[] lastNames = {
        "Silva","Santos","Ferreira","Pereira","Oliveira","Costa","Rodrigues","Martins","Jesus","Sousa",
        "Fernandes","Gomes","Lopes","Marques","Alves","Ribeiro","Pinto","Carvalho","Teixeira","Correia"
    };

    Random rnd = new Random(42L);
    for (int i = current; i < targetCount; i++) {
      // Escolha determinÃ­stica (seed fixa) para que o demo seja estÃ¡vel entre execuÃ§Ãµes.
      String fn = firstNames[rnd.nextInt(firstNames.length)];
      String ln = lastNames[rnd.nextInt(lastNames.length)];
      String ln2 = lastNames[rnd.nextInt(lastNames.length)];
      String fullLast = ln.equals(ln2) ? ln : (ln + " " + ln2);

      int year = 2004 + rnd.nextInt(12); // 2004-2015
      int month = 1 + rnd.nextInt(12);
      int day = 1 + rnd.nextInt(28);
      LocalDate birth = LocalDate.of(year, month, day);

      String email = "aluno" + (i + 1) + "@escola.local";
      String phone = "9" + String.format("%08d", rnd.nextInt(100_000_000));

      Student s =
          new Student(Ids.newId("STU"), fn, fullLast, email, phone, birth);
      data.putStudent(s);
    }
    save(data);
  }

  /** Gera professores de demonstraÃ§Ã£o atÃ© atingir {@code targetCount}. */
  private void ensureSeedTeachers(SchoolData data, int targetCount) {
    if (targetCount <= 0) return;
    int current = data.teachers().size();
    if (current >= targetCount) return;

    String[] firstNames = {
        "Ana","Beatriz","Carla","Daniela","Eduarda","Fatima","Ines","Joana","Leonor","Maria",
        "Rita","Sara","Sofia","Teresa","Vera","Bruno","Carlos","Diogo","Eduardo","Filipe",
        "Goncalo","Hugo","Joao","Luis","Miguel","Nuno","Pedro","Rafael","Rodrigo","Tiago"
    };
    String[] lastNames = {
        "Silva","Santos","Ferreira","Pereira","Oliveira","Costa","Rodrigues","Martins","Sousa",
        "Fernandes","Gomes","Lopes","Marques","Alves","Ribeiro","Pinto","Carvalho","Teixeira","Correia"
    };
    String[] areas = {
        "Matematica","Portugues","Historia","Geografia","Fisica","Quimica","Biologia",
        "Informatica","Ingles","Educacao Fisica","Artes","Economia"
    };

    Random rnd = new Random(77L);
    for (int i = current; i < targetCount; i++) {
      String fn = firstNames[rnd.nextInt(firstNames.length)];
      String ln = lastNames[rnd.nextInt(lastNames.length)];
      String area = areas[rnd.nextInt(areas.length)];
      String email = "prof" + (i + 1) + "@escola.local";
      String phone = "2" + String.format("%08d", rnd.nextInt(100_000_000));
      Teacher t = new Teacher(Ids.newId("TEA"), fn, ln, email, phone, area);
      data.putTeacher(t);
    }
    save(data);
  }

  /** Gera cursos de demonstraÃ§Ã£o atÃ© atingir {@code targetCount}. */
  private void ensureSeedCourses(SchoolData data, int targetCount) {
    if (targetCount <= 0) return;
    int current = data.courses().size();
    if (current >= targetCount) return;

    String[] names = {
        "Matematica I","Portugues I","Historia Moderna","Geografia Humana","Fisica Basica",
        "Quimica Basica","Biologia I","Introducao a Programacao","Ingles A2","Artes Visuais",
        "Economia I","Bases de Dados","Redes de Computadores","Literatura"
    };
    String[] desc = {
        "Fundamentos e exercicios praticos.",
        "Conteudos essenciais e avaliacao continua.",
        "Aulas teoricas e praticas com projetos.",
        "Trabalho em grupo e mini-projetos.",
        "Foco em competencias e resultados."
    };

    Random rnd = new Random(99L);
    for (int i = current; i < targetCount; i++) {
      String name = names[i % names.length];
      String description = desc[rnd.nextInt(desc.length)];
      int hours = 30 + rnd.nextInt(91); // 30-120
      Course c = new Course(Ids.newId("CRS"), name, description, hours);
      data.putCourse(c);
    }
    save(data);
  }

  /**
   * Gera sessÃµes/horÃ¡rios default para cursos que ainda nÃ£o tenham horÃ¡rios.
   *
   * <p>A regra do horÃ¡rio default estÃ¡ em {@link DefaultSchedules}.</p>
   */
  private void ensureSeedCourseSchedules(SchoolData data) {
    int added = 0;
    for (Course c : data.courses().values()) {
      List<CourseSession> existing = data.courseSessions().get(c.id());
      if (existing != null && !existing.isEmpty()) continue;
      data.putCourseSessions(c.id(), DefaultSchedules.buildForCourse(c.id()));
      added++;
    }
    if (added > 0) save(data);
  }

  /** Gera matrÃ­culas aleatÃ³rias (com estado e nota opcional) atÃ© atingir {@code targetCount}. */
  private void ensureSeedEnrollments(SchoolData data, int targetCount) {
    if (targetCount <= 0) return;
    int current = data.enrollments().size();
    if (current >= targetCount) return;
    if (data.students().isEmpty() || data.courses().isEmpty()) return;

    List<Student> students = new ArrayList<>(data.students().values());
    List<Course> courses = new ArrayList<>(data.courses().values());
    Random rnd = new Random(123L);

    int needed = targetCount - current;
    int created = 0;
    int attempts = 0;
    while (created < needed && attempts < needed * 25) {
      attempts++;
      Student s = students.get(rnd.nextInt(students.size()));
      Course c = courses.get(rnd.nextInt(courses.size()));
      boolean exists =
          data.enrollments().values().stream()
              .anyMatch(
                  e ->
                      e.studentId().equals(s.id())
                          && e.courseId().equals(c.id())
                          && e.status() == EnrollmentStatus.ACTIVE);
      if (exists) continue;
      EnrollmentStatus status =
          rnd.nextDouble() < 0.18 ? EnrollmentStatus.COMPLETED : EnrollmentStatus.ACTIVE;
      Double grade = null;
      if (status == EnrollmentStatus.COMPLETED) {
        grade = 1.0 + rnd.nextInt(20); // 1-20
      }
      Enrollment e =
          new Enrollment(
              Ids.newId("ENR"),
              s.id(),
              c.id(),
              Instant.now().minusSeconds(rnd.nextInt(60 * 60 * 24 * 120)),
              status,
              grade);
      data.putEnrollment(e);
      created++;
    }
    if (created > 0) save(data);
  }

  /**
   * Garante um nÃºmero mÃ­nimo de matrÃ­culas com nota (para relatÃ³rios/boletins terem conteÃºdo).
   *
   * <p>Seleciona matrÃ­culas ativas sem nota e converte-as em concluÃ­das com nota aleatÃ³ria.</p>
   */
  private void ensureSeedGrades(SchoolData data, int targetGraded) {
    if (targetGraded <= 0) return;
    if (data.enrollments().isEmpty()) return;

    int gradedNow = 0;
    List<Enrollment> candidates = new ArrayList<>();
    for (Enrollment e : data.enrollments().values()) {
      if (e.grade().isPresent()) gradedNow++;
      if (!e.grade().isPresent() && e.status() == EnrollmentStatus.ACTIVE) {
        candidates.add(e);
      }
    }
    if (gradedNow >= targetGraded) return;
    if (candidates.isEmpty()) return;

    int needed = targetGraded - gradedNow;
    Random rnd = new Random(555L);
    int changes = 0;
    for (int i = 0; i < needed && !candidates.isEmpty(); i++) {
      Enrollment pick = candidates.remove(rnd.nextInt(candidates.size()));
      Double grade = 1.0 + rnd.nextInt(20); // 1-20
      Enrollment updated =
          new Enrollment(
              pick.id(),
              pick.studentId(),
              pick.courseId(),
              pick.enrolledAt(),
              EnrollmentStatus.COMPLETED,
              grade);
      data.putEnrollment(updated);
      changes++;
    }
    if (changes > 0) save(data);
  }

  /**
   * Garante que cada aluno tem pelo menos {@code minCoursesWithGradesPerStudent} cursos com nota.
   *
   * <p>Isto "prepara" o sistema para telas de perfil/resultados do aluno sem ficar vazio.</p>
   *
   * <p>EstratÃ©gia:
   *
   * <ol>
   *   <li>Indexa as matrÃ­culas mais recentes por (aluno, curso);
   *   <li>Para cada aluno, tenta primeiro atribuir nota a matrÃ­culas existentes sem nota;
   *   <li>Se ainda faltar, cria novas matrÃ­culas concluÃ­das com nota para cursos em falta.
   * </ol>
   */
  private void ensureSeedBoletins(SchoolData data, int minCoursesWithGradesPerStudent) {
    if (minCoursesWithGradesPerStudent <= 0) return;
    if (data.students().isEmpty()) return;
    if (data.courses().size() < minCoursesWithGradesPerStudent) {
      ensureSeedCourses(data, minCoursesWithGradesPerStudent);
    }
    if (data.courses().isEmpty()) return;

    List<Course> courses = new ArrayList<>(data.courses().values());

    // Index existing enrollments for quick lookups.
    java.util.Map<String, java.util.Map<String, Enrollment>> latestByStudentCourse = new java.util.HashMap<>();
    java.util.Map<String, java.util.Map<String, Enrollment>> gradedLatestByStudentCourse = new java.util.HashMap<>();

    for (Enrollment e : data.enrollments().values()) {
      latestByStudentCourse
          .computeIfAbsent(e.studentId(), k -> new java.util.HashMap<>())
          .merge(
              e.courseId(),
              e,
              (a, b) -> a.enrolledAt().isAfter(b.enrolledAt()) ? a : b);

      if (e.grade().isPresent()) {
        gradedLatestByStudentCourse
            .computeIfAbsent(e.studentId(), k -> new java.util.HashMap<>())
            .merge(
                e.courseId(),
                e,
                (a, b) -> a.enrolledAt().isAfter(b.enrolledAt()) ? a : b);
      }
    }

    boolean changed = false;
    for (Student s : data.students().values()) {
      String studentId = s.id();
      java.util.Map<String, Enrollment> gradedByCourse =
          gradedLatestByStudentCourse.computeIfAbsent(studentId, k -> new java.util.HashMap<>());
      java.util.Map<String, Enrollment> latestByCourse =
          latestByStudentCourse.computeIfAbsent(studentId, k -> new java.util.HashMap<>());

      int have = gradedByCourse.size();
      if (have >= minCoursesWithGradesPerStudent) continue;

      long seed = 1000L;
      seed = seed * 31 + studentId.hashCode();
      Random rnd = new Random(seed);

      // First, upgrade existing enrollments for this student that have no grade.
      for (Enrollment e : new ArrayList<>(latestByCourse.values())) {
        if (gradedByCourse.size() >= minCoursesWithGradesPerStudent) break;
        if (e.grade().isPresent()) continue;

        Double grade = 1.0 + rnd.nextInt(20);
        Enrollment updated =
            new Enrollment(
                e.id(),
                e.studentId(),
                e.courseId(),
                e.enrolledAt(),
                EnrollmentStatus.COMPLETED,
                grade);
        data.putEnrollment(updated);
        gradedByCourse.put(updated.courseId(), updated);
        latestByCourse.put(updated.courseId(), updated);
        changed = true;
      }

      // If still short, create new graded enrollments for missing courses.
      int needed = minCoursesWithGradesPerStudent - gradedByCourse.size();
      if (needed <= 0) continue;

      List<Course> candidates = new ArrayList<>();
      for (Course c : courses) {
        if (!gradedByCourse.containsKey(c.id())) {
          candidates.add(c);
        }
      }

      int tries = 0;
      while (needed > 0 && !candidates.isEmpty() && tries < 500) {
        tries++;
        Course c = candidates.remove(rnd.nextInt(candidates.size()));
        Double grade = 1.0 + rnd.nextInt(20);
        Enrollment created =
            new Enrollment(
                Ids.newId("ENR"),
                studentId,
                c.id(),
                Instant.now().minusSeconds(rnd.nextInt(60 * 60 * 24 * 365)),
                EnrollmentStatus.COMPLETED,
                grade);
        data.putEnrollment(created);
        gradedByCourse.put(c.id(), created);
        latestByCourse.put(c.id(), created);
        changed = true;
        needed--;
      }
    }

    if (changed) save(data);
  }
}

