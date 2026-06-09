# Relatorio do Projeto - Sistema de Gestao Escolar

## 1. Enquadramento
Este projeto foi desenvolvido no contexto da UC de Programacao Orientada a Objetos (POO), com o objetivo de construir uma aplicacao desktop para gestao escolar usando Java Swing.

O sistema permite gerir alunos, professores, cursos, matriculas, utilizadores e apresentar informacao academica (boletins e horarios) de forma visual.

## 2. Objetivos do Projeto
- Aplicar conceitos de POO num caso real.
- Organizar o software por camadas (modelo, servicos, persistencia, interface).
- Garantir separacao de responsabilidades e baixo acoplamento.
- Manter uma aplicacao funcional, com persistencia local e autenticacao.
- Refatorar a camada de negocio para uma estrutura decomposta e mais facil de manter.

## 3. Tecnologias Utilizadas
- Linguagem: Java 21+ (testado em Java 25)
- Interface grafica: Swing
- Persistencia: Serializacao Java (`data/school.dat`)
- Execucao/automacao: PowerShell (`run.ps1`)

## 4. Estrutura Final (Pasta Unica e Simples)
Estrutura final do projeto:
- `school/` codigo fonte
- `run.ps1` script de build e execucao
- `README.md` guia rapido
- `.gitignore`

Foram removidos artefactos desnecessarios para entrega (pastas de IDE, output de compilacao e ficheiros auxiliares nao essenciais).

## 5. Arquitetura e Decomposicao POO
O projeto segue uma arquitetura por camadas:

- `model`: entidades de dominio imutaveis (`Student`, `Teacher`, `Course`, `Enrollment`, etc.)
- `persistence`: leitura/escrita de dados (`SchoolData`, `SchoolDataStore`)
- `service`: regras de negocio e validacoes
- `ui`: interface grafica e interacao com o utilizador
- `util`: utilitarios transversais (`Ids`, `PasswordHasher`, `DefaultSchedules`)

### 5.1 Refatoracao da Camada Service
Antes da refatoracao, a classe `SchoolService` concentrava demasiadas responsabilidades.

Depois da decomposicao:
- `SchoolService`: fachada (Facade), mantem API estavel para a UI e delega responsabilidades.
- `StudentCrudService`: operacoes de alunos.
- `TeacherCrudService`: operacoes de professores.
- `CourseCrudService`: operacoes de cursos.
- `EnrollmentManagementService`: ciclo de vida de matriculas.
- `StudentScheduleService`: geracao de horario semanal.
- `StudentReportService`: construcao do boletim/relatorio do aluno.
- `EntityValidation`: validacoes comuns reutilizaveis.

### 5.2 Principios de POO Aplicados
- Responsabilidade Unica (SRP): cada classe da camada `service` tem um foco unico.
- Composicao: `SchoolService` compoe os subservicos.
- Encapsulamento: regras internas ficam escondidas em classes especializadas.
- Baixo acoplamento: mudancas num subdominio afetam menos o resto da aplicacao.
- Coesao elevada: classes pequenas e orientadas ao seu contexto funcional.

## 6. Funcionalidades Implementadas
- Autenticacao de utilizadores (`admin` por defeito).
- Gestao CRUD de alunos, professores e cursos.
- Gestao de matriculas:
  - inscricao em curso
  - alteracao de estado
  - atribuicao de nota
- Dashboard com indicadores.
- Perfil de aluno com:
  - resultados por disciplina
  - metricas academicas
  - horario semanal
- Persistencia local em ficheiro.

## 7. Requisitos Funcionais e Nao Funcionais

### 7.1 Requisitos Funcionais
- RF01: O sistema deve permitir autenticacao de utilizadores atraves de username e palavra-passe.
- RF02: O sistema deve criar automaticamente um utilizador `admin` por defeito quando necessario.
- RF03: O sistema deve permitir listar, pesquisar, criar, editar e remover alunos.
- RF04: O sistema deve permitir listar, pesquisar, criar, editar e remover professores.
- RF05: O sistema deve permitir listar, pesquisar, criar, editar e remover cursos.
- RF06: O sistema deve permitir matricular um aluno num curso existente.
- RF07: O sistema deve impedir matriculas ativas duplicadas para o mesmo aluno e curso.
- RF08: O sistema deve permitir alterar o estado de uma matricula.
- RF09: O sistema deve permitir atribuir ou atualizar notas entre 0 e 20.
- RF10: O sistema deve apresentar indicadores no dashboard.
- RF11: O sistema deve apresentar perfil de aluno com resultados, metricas academicas e horario semanal.
- RF12: O sistema deve persistir os dados localmente em `data/school.dat`.
- RF13: O sistema deve permitir gerir utilizadores, incluindo criacao, alteracao de perfil e reposicao de palavra-passe.

### 7.2 Requisitos Nao Funcionais
- RNF01: A aplicacao deve ser desktop e usar Java Swing para a interface grafica.
- RNF02: O codigo deve seguir uma arquitetura por camadas para separar UI, servicos, persistencia e modelo.
- RNF03: As entidades de dominio devem ser serializaveis para suportar persistencia local.
- RNF04: As regras de negocio devem validar dados obrigatorios, duplicados e valores invalidos.
- RNF05: A aplicacao deve manter uma API estavel na fachada `SchoolService` para reduzir impacto na UI.
- RNF06: O sistema deve guardar palavras-passe com hash e salt, evitando armazenamento em texto claro.
- RNF07: O arranque deve ser simples, com dados de demonstracao gerados automaticamente.
- RNF08: A estrutura deve favorecer manutencao atraves de classes pequenas e coesas.
- RNF09: A persistencia deve usar cache em memoria para reduzir leituras repetidas ao ficheiro.

## 8. User Stories
- Como administrador, quero autenticar-me no sistema para aceder as funcionalidades de gestao.
- Como administrador, quero gerir utilizadores para controlar quem pode utilizar a aplicacao.
- Como funcionario, quero criar e editar alunos para manter os dados escolares atualizados.
- Como funcionario, quero criar e editar professores para organizar o corpo docente.
- Como funcionario, quero criar e editar cursos para manter a oferta formativa atualizada.
- Como funcionario, quero matricular alunos em cursos para registar inscricoes.
- Como funcionario, quero alterar estados de matriculas para acompanhar o seu ciclo de vida.
- Como funcionario, quero registar notas para consultar resultados academicos.
- Como funcionario, quero consultar o dashboard para obter uma visao geral da escola.
- Como funcionario, quero consultar o perfil, boletim e horario de um aluno para acompanhar o seu progresso.

## 9. Diagramas Mermaid

### 9.1 Casos de Uso
```mermaid
flowchart LR
  Admin((Administrador))
  Staff((Funcionario))

  Login([Autenticar-se])
  Dashboard([Consultar dashboard])
  Users([Gerir utilizadores])
  Students([Gerir alunos])
  Teachers([Gerir professores])
  Courses([Gerir cursos])
  Enrollments([Gerir matriculas])
  Grades([Atribuir notas])
  Profile([Consultar perfil do aluno])
  Persistence([Guardar dados localmente])

  Admin --> Login
  Staff --> Login
  Admin --> Users
  Admin --> Dashboard
  Staff --> Dashboard
  Staff --> Students
  Staff --> Teachers
  Staff --> Courses
  Staff --> Enrollments
  Staff --> Grades
  Staff --> Profile

  Users -. inclui .-> Persistence
  Students -. inclui .-> Persistence
  Teachers -. inclui .-> Persistence
  Courses -. inclui .-> Persistence
  Enrollments -. inclui .-> Persistence
  Grades -. inclui .-> Persistence
```

### 9.2 Diagrama de Classes
```mermaid
classDiagram
  class AppFrame {
    +mostrarViews()
  }

  class LoginDialog {
    +autenticar()
  }

  class AuthService {
    +authenticate(username, password)
    +listUsers(query)
    +createUser(username, password, role)
    +updateUserRole(username, role)
    +resetPassword(username, password)
    +deleteUser(username)
  }

  class SchoolService {
    +listStudents(query)
    +createStudent(...)
    +listTeachers(query)
    +createTeacher(...)
    +listCourses(query)
    +createCourse(...)
    +enroll(studentId, courseId)
    +setEnrollmentStatus(enrollmentId, status)
    +setEnrollmentGrade(enrollmentId, grade)
    +buildStudentReport(studentId)
    +buildStudentSchedule(studentId)
  }

  class StudentCrudService
  class TeacherCrudService
  class CourseCrudService
  class EnrollmentManagementService
  class StudentReportService
  class StudentScheduleService

  class SchoolDataStore {
    +load() SchoolData
    +save()
    +save(data)
  }

  class SchoolData {
    +students() Map
    +teachers() Map
    +courses() Map
    +enrollments() Map
    +users() Map
    +courseSessions() Map
  }

  class Student {
    +id()
    +fullName()
    +email()
    +phone()
    +birthDate()
  }

  class Teacher {
    +id()
    +fullName()
    +email()
    +subjectArea()
  }

  class Course {
    +id()
    +name()
    +description()
    +workloadHours()
  }

  class Enrollment {
    +id()
    +studentId()
    +courseId()
    +status()
    +grade()
  }

  class CourseSession {
    +day()
    +start()
    +end()
  }

  class User {
    +username()
    +passwordHash()
    +passwordSalt()
    +role()
  }

  class Role {
    <<enumeration>>
    ADMIN
    STAFF
  }

  class EnrollmentStatus {
    <<enumeration>>
    ACTIVE
    COMPLETED
    CANCELED
  }

  AppFrame --> SchoolService
  LoginDialog --> AuthService
  AuthService --> SchoolDataStore
  SchoolService *-- StudentCrudService
  SchoolService *-- TeacherCrudService
  SchoolService *-- CourseCrudService
  SchoolService *-- EnrollmentManagementService
  SchoolService *-- StudentReportService
  SchoolService *-- StudentScheduleService
  StudentCrudService --> SchoolDataStore
  TeacherCrudService --> SchoolDataStore
  CourseCrudService --> SchoolDataStore
  EnrollmentManagementService --> SchoolDataStore
  StudentReportService --> SchoolDataStore
  StudentScheduleService --> SchoolDataStore
  SchoolDataStore --> SchoolData
  SchoolData o-- Student
  SchoolData o-- Teacher
  SchoolData o-- Course
  SchoolData o-- Enrollment
  SchoolData o-- User
  SchoolData o-- CourseSession
  User --> Role
  Enrollment --> EnrollmentStatus
  Student "1" <-- "0..*" Enrollment : studentId
  Course "1" <-- "0..*" Enrollment : courseId
  Course "1" <-- "0..*" CourseSession : courseId
```

### 9.3 Diagrama de Sequencia - Criar Matricula
```mermaid
sequenceDiagram
  actor Utilizador
  participant UI as EnrollmentsView/EnrollDialog
  participant Facade as SchoolService
  participant Matriculas as EnrollmentManagementService
  participant Store as SchoolDataStore
  participant Data as SchoolData

  Utilizador->>UI: Escolhe aluno e curso
  UI->>Facade: enroll(studentId, courseId)
  Facade->>Matriculas: enroll(studentId, courseId)
  Matriculas->>Store: load()
  Store-->>Matriculas: SchoolData
  Matriculas->>Data: valida aluno, curso e duplicados

  alt dados invalidos
    Matriculas-->>Facade: ValidationException
    Facade-->>UI: erro de validacao
    UI-->>Utilizador: Mostra mensagem de erro
  else dados validos
    Matriculas->>Data: putEnrollment(novaMatricula)
    Matriculas->>Store: save()
    Store-->>Matriculas: dados persistidos
    Matriculas-->>Facade: Enrollment
    Facade-->>UI: Enrollment criada
    UI-->>Utilizador: Atualiza tabela de matriculas
  end
```

## 10. Persistencia e Dados de Demonstracao
`SchoolDataStore` garante:
- carregamento/gravacao com cache em memoria
- criacao automatica do utilizador `admin`
- geracao de dados de demonstracao quando necessario:
  - alunos
  - professores
  - cursos
  - matriculas e notas

Isto facilita demonstracao e testes funcionais sem configuracao manual extensa.

## 11. Qualidade, Validacao e Testes
- O projeto foi recompilado com sucesso apos a refatoracao (`./run.ps1 build`).
- A API publica de `SchoolService` foi mantida para nao quebrar a UI.
- Foram adicionados comentarios/Javadocs no codigo para apoiar explicacao em contexto de UC.

Nota: atualmente a validacao principal foi feita por build e verificacao funcional manual da aplicacao.

## 12. Dificuldades e Decisoes Tecnicas
- Maior desafio: decompor a logica sem quebrar o comportamento da interface.
- Decisao principal: usar `SchoolService` como fachada para preservar compatibilidade.
- Resultado: ganho de manutenibilidade sem alterar fluxos principais da aplicacao.

## 13. Melhorias Futuras
- Criar testes automatizados (unitarios e integracao) para os servicos.
- Introduzir interfaces para facilitar mock/stub em testes.
- Evoluir persistencia para formato mais robusto (ex.: base de dados).
- Melhorar tratamento de erros de IO e logging estruturado.
- Adicionar controlo de autorizacao por perfil em mais operacoes da UI.

## 14. Conclusao
O projeto cumpre os objetivos da UC ao demonstrar aplicacao pratica de POO num sistema funcional.  
A refatoracao melhorou significativamente a organizacao interna, mantendo todas as funcionalidades e tornando o codigo mais claro para manutencao, evolucao e apresentacao academica.
