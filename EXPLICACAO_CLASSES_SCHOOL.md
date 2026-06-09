# Explicacao das Classes do Projeto School

Este documento explica, de forma simples e detalhada, o papel de cada classe do projeto **Sistema de Gestao Escolar**.

O projeto esta organizado em camadas:

- **`model`**: classes que representam os dados principais da escola.
- **`persistence`**: classes que guardam e carregam os dados.
- **`service`**: classes com regras de negocio.
- **`ui`**: classes da interface grafica Swing.
- **`util`**: classes auxiliares usadas em varias partes do sistema.

---

## 1. Visao geral

| Classe | Pacote/Ficheiro | Funcao principal |
| --- | --- | --- |
| `App` | `school/App.java` | Ponto de entrada da aplicacao. |
| `Course` | `school/model/Course.java` | Representa um curso/disciplina. |
| `CourseSession` | `school/model/CourseSession.java` | Representa uma aula de um curso num dia e hora. |
| `Enrollment` | `school/model/Enrollment.java` | Representa a matricula de um aluno num curso. |
| `EnrollmentStatus` | `school/model/EnrollmentStatus.java` | Enum com estados da matricula. |
| `Role` | `school/model/Role.java` | Enum com perfis de utilizador. |
| `Student` | `school/model/Student.java` | Representa um aluno. |
| `Teacher` | `school/model/Teacher.java` | Representa um professor. |
| `User` | `school/model/User.java` | Representa uma conta de login. |
| `SchoolData` | `school/persistence/SchoolData.java` | Guarda todos os dados em memoria. |
| `SchoolDataStore` | `school/persistence/SchoolDataStore.java` | Le e grava os dados em `data/school.dat`. |
| `SchoolService` | `school/service/SchoolService.java` | Fachada principal da camada de negocio. |
| `AuthService` | `school/service/AuthService.java` | Login e gestao de utilizadores. |
| `StudentCrudService` | `school/service/StudentCrudService.java` | Criar, listar, editar e apagar alunos. |
| `TeacherCrudService` | `school/service/TeacherCrudService.java` | Criar, listar, editar e apagar professores. |
| `CourseCrudService` | `school/service/CourseCrudService.java` | Criar, listar, editar e apagar cursos. |
| `EnrollmentManagementService` | `school/service/EnrollmentManagementService.java` | Gere matriculas, estados e notas. |
| `StudentReportService` | `school/service/StudentReportService.java` | Cria boletins e metricas do aluno. |
| `StudentScheduleService` | `school/service/StudentScheduleService.java` | Cria horario semanal do aluno. |
| `EntityValidation` | `school/service/EntityValidation.java` | Validacoes comuns. |
| `ValidationException` | `school/service/ValidationException.java` | Erro de validacao apresentado pela UI. |
| `AppFrame` | `school/ui/AppFrame.java` | Janela principal da aplicacao. |
| `LoginDialog` | `school/ui/LoginDialog.java` | Janela de login. |
| `Routes` | `school/ui/Routes.java` | Constantes das paginas da aplicacao. |

---

## 2. Classe `App`

**Ficheiro:** `school/App.java`

`App` e o ponto de entrada do programa. E a primeira classe executada quando se corre a aplicacao.

### O que faz

- Instala o tema visual com `ThemeInstaller.installVibrant()`.
- Cria o ficheiro de dados em `data/school.dat`.
- Cria `SchoolDataStore`, `SchoolService` e `AuthService`.
- Abre o `LoginDialog`.
- Se o login for valido, abre a janela principal `AppFrame`.
- Se o utilizador cancelar ou falhar o login, termina a aplicacao.

### Porque e importante

Ela liga as partes principais do sistema: tema, persistencia, servicos, login e interface principal.

---

## 3. Classes do pacote `model`

As classes do pacote `model` representam os conceitos principais da escola. Sao classes de dominio.

### `Course`

**Ficheiro:** `school/model/Course.java`

Representa um curso ou disciplina.

Guarda:

- `id`: identificador unico do curso.
- `name`: nome do curso.
- `description`: descricao do curso.
- `workloadHours`: carga horaria em horas.

E uma classe imutavel: depois de criada, os seus valores nao mudam. Para editar um curso, o sistema cria um novo objeto `Course` com o mesmo `id` e dados atualizados.

### `CourseSession`

**Ficheiro:** `school/model/CourseSession.java`

Representa um bloco de aula de um curso.

Guarda:

- `day`: dia da semana.
- `start`: hora de inicio.
- `end`: hora de fim.

Tem uma validacao importante: a hora de fim tem de ser depois da hora de inicio.

E usada para criar horarios dos cursos e depois construir o horario de cada aluno.

### `Enrollment`

**Ficheiro:** `school/model/Enrollment.java`

Representa a matricula de um aluno num curso.

Guarda:

- `id`: identificador da matricula.
- `studentId`: id do aluno.
- `courseId`: id do curso.
- `enrolledAt`: data/hora da inscricao.
- `status`: estado da matricula.
- `grade`: nota, que pode existir ou nao.

O metodo `grade()` devolve um `OptionalDouble`, porque uma matricula pode ainda nao ter nota.

### `EnrollmentStatus`

**Ficheiro:** `school/model/EnrollmentStatus.java`

Enum que define os estados possiveis de uma matricula:

- `ACTIVE`: matricula ativa.
- `COMPLETED`: curso concluido.
- `CANCELED`: matricula cancelada.

### `Role`

**Ficheiro:** `school/model/Role.java`

Enum que define o perfil de um utilizador:

- `ADMIN`: administrador, com acesso a gestao de utilizadores.
- `STAFF`: funcionario, com acesso as areas principais da escola.

### `Student`

**Ficheiro:** `school/model/Student.java`

Representa um aluno.

Guarda:

- `id`: identificador do aluno.
- `firstName`: primeiro nome.
- `lastName`: ultimo nome.
- `email`: email.
- `phone`: telefone.
- `birthDate`: data de nascimento.

Tem o metodo `fullName()`, que junta primeiro e ultimo nome para apresentar na interface.

### `Teacher`

**Ficheiro:** `school/model/Teacher.java`

Representa um professor.

Guarda:

- `id`: identificador do professor.
- `firstName`: primeiro nome.
- `lastName`: ultimo nome.
- `email`: email.
- `phone`: telefone.
- `subjectArea`: area ou disciplina do professor.

Tal como `Student`, tem o metodo `fullName()`.

### `User`

**Ficheiro:** `school/model/User.java`

Representa uma conta de utilizador para login.

Guarda:

- `username`: nome de utilizador.
- `passwordHash`: hash da palavra-passe.
- `passwordSalt`: salt usado no hash.
- `role`: perfil do utilizador (`ADMIN` ou `STAFF`).

Importante: a palavra-passe real nao e guardada. O sistema guarda apenas hash e salt, o que e mais seguro.

---

## 4. Classes do pacote `persistence`

Estas classes tratam da persistencia, ou seja, de guardar e carregar dados.

### `SchoolData`

**Ficheiro:** `school/persistence/SchoolData.java`

`SchoolData` e o "contentor" principal dos dados da escola.

Guarda mapas de:

- alunos;
- professores;
- cursos;
- matriculas;
- utilizadores;
- sessoes/horarios dos cursos.

Cada mapa usa o `id` ou `username` como chave. Isto torna mais rapido encontrar, editar ou remover dados.

Tambem tem metodos como:

- `putStudent(...)`;
- `putTeacher(...)`;
- `putCourse(...)`;
- `putEnrollment(...)`;
- `putUser(...)`;
- `putCourseSessions(...)`.

Estes metodos centralizam a forma como cada objeto entra nos mapas.

### `SchoolDataStore`

**Ficheiro:** `school/persistence/SchoolDataStore.java`

`SchoolDataStore` e a classe responsavel por guardar e carregar o ficheiro `data/school.dat`.

### O que faz

- Carrega dados do disco.
- Guarda dados no disco.
- Mantem uma cache em memoria.
- Cria o utilizador `admin` por defeito.
- Gera dados de demonstracao quando ha poucos dados.
- Cria alunos, professores, cursos, matriculas, notas e horarios iniciais.

### Como funciona

Quando `load()` e chamado:

1. verifica se ja existe cache;
2. se nao existir, tenta ler `data/school.dat`;
3. se o ficheiro nao existir ou der erro, cria `SchoolData` vazio;
4. garante que existe o utilizador `admin`;
5. gera dados de exemplo para a aplicacao nao abrir vazia.

Quando `save()` e chamado, escreve o objeto `SchoolData` no disco usando serializacao Java.

### Porque e importante

Sem esta classe, os dados seriam perdidos sempre que a aplicacao fechasse.

---

## 5. Classes do pacote `service`

As classes de `service` guardam as regras de negocio. Sao elas que validam dados e alteram o estado da escola.

### `SchoolService`

**Ficheiro:** `school/service/SchoolService.java`

`SchoolService` e uma fachada. Isto significa que a UI fala quase sempre com esta classe, e ela delega o trabalho para servicos mais pequenos.

### O que faz

- Lista e conta alunos.
- Cria, edita e apaga alunos.
- Lista e conta professores.
- Cria, edita e apaga professores.
- Lista e conta cursos.
- Cria, edita e apaga cursos.
- Lista matriculas.
- Matricula alunos em cursos.
- Altera estado e nota de matriculas.
- Cria horario de aluno.
- Cria relatorio/boletim de aluno.
- Procura aluno ou curso por id.

### Porque e importante

A UI fica mais simples porque nao precisa conhecer todos os servicos internos. Ela chama `SchoolService`, e esta classe encaminha para o servico certo.

### `AuthService`

**Ficheiro:** `school/service/AuthService.java`

Responsavel por autenticacao e gestao de utilizadores.

### O que faz

- Valida login com `username` e palavra-passe.
- Lista utilizadores.
- Cria utilizadores.
- Altera o perfil (`Role`) de um utilizador.
- Redefine palavra-passe.
- Apaga utilizadores.
- Impede apagar o utilizador `admin`.

Usa `PasswordHasher` para verificar e criar hashes de palavra-passe.

### `StudentCrudService`

**Ficheiro:** `school/service/StudentCrudService.java`

Servico especializado em alunos.

### O que faz

- Lista alunos com pesquisa por nome, email ou telefone.
- Conta alunos.
- Cria alunos.
- Atualiza alunos.
- Apaga alunos.
- Remove as matriculas de um aluno quando ele e apagado.
- Procura aluno por `id`.

### `TeacherCrudService`

**Ficheiro:** `school/service/TeacherCrudService.java`

Servico especializado em professores.

### O que faz

- Lista professores com pesquisa por nome, email ou area.
- Conta professores.
- Cria professores.
- Atualiza professores.
- Apaga professores.

### `CourseCrudService`

**Ficheiro:** `school/service/CourseCrudService.java`

Servico especializado em cursos.

### O que faz

- Lista cursos com pesquisa por nome ou descricao.
- Conta cursos.
- Cria cursos.
- Atualiza cursos.
- Apaga cursos.
- Remove matriculas e horarios ligados ao curso apagado.
- Garante que um curso novo tem horario default.
- Procura curso por `id`.

### `EnrollmentManagementService`

**Ficheiro:** `school/service/EnrollmentManagementService.java`

Servico especializado nas matriculas.

### O que faz

- Lista todas as matriculas.
- Lista matriculas de um aluno especifico.
- Conta matriculas ativas.
- Matricula um aluno num curso.
- Impede matricula ativa duplicada no mesmo curso.
- Altera o estado da matricula.
- Altera a nota da matricula.
- Valida que a nota esta entre 0 e 20.

### `StudentReportService`

**Ficheiro:** `school/service/StudentReportService.java`

Cria o boletim academico de um aluno.

### O que faz

- Vai buscar as matriculas do aluno.
- Agrupa resultados por curso.
- Escolhe a matricula mais relevante por disciplina.
- Prefere matriculas com nota quando existem.
- Cria linhas de relatorio (`StudentReportRow`).
- Calcula metricas:
  - total de disciplinas;
  - disciplinas concluidas;
  - disciplinas com nota;
  - aprovacoes;
  - media simples;
  - media ponderada pela carga horaria.

### `StudentScheduleService`

**Ficheiro:** `school/service/StudentScheduleService.java`

Cria o horario semanal de um aluno.

### O que faz

- Analisa matriculas do aluno.
- Ignora matriculas canceladas.
- Escolhe a melhor matricula por curso.
- Gera blocos de horario entre 08:00 e 20:00.
- Evita sobreposicao de aulas.
- Evita excesso de disciplinas no mesmo dia.
- Usa uma seed deterministica, para o mesmo aluno ter horario estavel.
- Devolve linhas `StudentScheduleRow` prontas para mostrar na UI.

### Classe interna `ScheduleSlot`

`ScheduleSlot` e uma classe interna usada so por `StudentScheduleService`.

Guarda:

- dia da semana;
- hora de inicio;
- hora de fim.

Serve apenas para ajudar o algoritmo a escolher e validar slots de horario.

### `EntityValidation`

**Ficheiro:** `school/service/EntityValidation.java`

Classe utilitaria de validacao.

### O que faz

- Verifica se campos obrigatorios estao preenchidos.
- Valida email simples.
- Faz `trim` seguro de strings.

Ajuda a evitar repeticao da mesma logica nos servicos de alunos, professores e cursos.

### `ValidationException`

**Ficheiro:** `school/service/ValidationException.java`

Excecao usada quando uma regra de validacao falha.

Exemplos:

- email invalido;
- aluno nao encontrado;
- nota fora de 0 a 20;
- palavra-passe demasiado curta.

A UI captura esta excecao e mostra uma mensagem amigavel ao utilizador.

---

## 6. Records de relatorio e horario

### `StudentReport`

**Ficheiro:** `school/service/report/StudentReport.java`

Record que representa o resultado completo do boletim de um aluno.

Guarda:

- linhas do boletim;
- total de cursos;
- cursos concluidos;
- cursos com nota;
- cursos aprovados;
- media;
- media ponderada.

### `StudentReportRow`

**Ficheiro:** `school/service/report/StudentReportRow.java`

Representa uma linha do boletim.

Cada linha corresponde a uma disciplina/curso e contem:

- id do curso;
- nome do curso;
- carga horaria;
- estado da matricula;
- nota;
- data.

### `StudentScheduleRow`

**Ficheiro:** `school/service/schedule/StudentScheduleRow.java`

Representa uma linha do horario do aluno.

Guarda:

- id do curso;
- nome do curso;
- dia da semana;
- hora de inicio;
- hora de fim.

---

## 7. Classes principais da interface (`ui`)

### `AppFrame`

**Ficheiro:** `school/ui/AppFrame.java`

`AppFrame` e a janela principal depois do login.

### O que faz

- Cria as paginas principais:
  - dashboard;
  - alunos;
  - professores;
  - cursos;
  - matriculas;
  - utilizadores.
- Usa `CardLayout` para trocar de pagina.
- Mostra `Sidebar` do lado esquerdo.
- Mostra `TopBar` no topo.
- Controla responsividade com `Breakpoint`.
- Esconde a pagina de utilizadores quando o utilizador nao e `ADMIN`.
- Permite terminar sessao.

### `LoginDialog`

**Ficheiro:** `school/ui/LoginDialog.java`

Janela modal de login.

### O que faz

- Mostra campos de utilizador e palavra-passe.
- Permite mostrar/ocultar a palavra-passe.
- Chama `AuthService.authenticate(...)`.
- Guarda o utilizador autenticado.
- Fecha se o login for valido.
- Mostra erro se as credenciais estiverem erradas.

### `Routes`

**Ficheiro:** `school/ui/Routes.java`

Classe com constantes de rotas usadas pelo `CardLayout`.

Exemplos:

- `DASHBOARD`;
- `STUDENTS`;
- `TEACHERS`;
- `COURSES`;
- `ENROLLMENTS`;
- `USERS`.

Evita escrever strings soltas em varias partes da UI.

---

## 8. Componentes reutilizaveis da UI

### `Avatar`

**Ficheiro:** `school/ui/components/Avatar.java`

Desenha um avatar circular com iniciais do utilizador ou aluno.

Usa gradiente e texto branco para criar um elemento visual simples.

### `ModernButton`

**Ficheiro:** `school/ui/components/ModernButton.java`

Botao personalizado da aplicacao.

### O que faz

- Desenha botoes com cantos arredondados.
- Suporta estados de hover, pressionado e desativado.
- Tem variantes visuais:
  - `PRIMARY`;
  - `SECONDARY`;
  - `DANGER`;
  - `GHOST`.
- Tem tons:
  - `LIGHT`;
  - `DARK`.

### `ModernButton.Variant`

Enum interno que define o tipo visual do botao.

### `ModernButton.Tone`

Enum interno que define se o botao esta sobre fundo claro ou escuro.

### `NavButton`

**Ficheiro:** `school/ui/components/NavButton.java`

Botao usado na `Sidebar`.

### O que faz

- Mostra uma opcao de navegacao.
- Tem estado ativo/inativo.
- Muda estilo ao passar o rato.
- Suporta modo compacto, mostrando abreviaturas.

### `ResponsiveGridPanel`

**Ficheiro:** `school/ui/components/ResponsiveGridPanel.java`

Painel em grelha que ajusta o numero de colunas conforme a largura.

E usado no dashboard para mostrar cartoes de estatisticas.

### `Sidebar`

**Ficheiro:** `school/ui/components/Sidebar.java`

Menu lateral da aplicacao.

### O que faz

- Mostra botoes para navegar entre paginas.
- Destaca a pagina atual.
- Suporta modo normal e modo compacto.
- Mostra a pagina `Utilizadores` apenas para `ADMIN`.
- Chama uma funcao quando o utilizador clica numa rota.

### `StatCard`

**Ficheiro:** `school/ui/components/StatCard.java`

Cartao de estatistica.

Mostra:

- titulo;
- valor;
- ponto colorido de destaque.

E usado no dashboard e no perfil do aluno.

### `TopBar`

**Ficheiro:** `school/ui/components/TopBar.java`

Barra superior da aplicacao.

### O que faz

- Mostra o utilizador autenticado.
- Mostra o perfil (`ADMIN` ou `STAFF`).
- Tem botao para compactar menu.
- Tem botao para sair.

---

## 9. Classes de pintura, tema e responsividade

### `GradientPanel`

**Ficheiro:** `school/ui/paint/GradientPanel.java`

Painel que pinta um fundo com gradiente.

E usado em fundos da aplicacao e da sidebar.

### `RoundedGradientPanel`

**Ficheiro:** `school/ui/paint/RoundedGradientPanel.java`

Painel com gradiente e cantos arredondados.

E usado quando se quer um card bonito com gradiente sem ultrapassar os cantos.

### `RoundedPanel`

**Ficheiro:** `school/ui/paint/RoundedPanel.java`

Painel base com cantos arredondados e borda opcional.

E usado como card visual em varias telas e dialogos.

### `Breakpoint`

**Ficheiro:** `school/ui/responsive/Breakpoint.java`

Enum que representa o tamanho da janela:

- `COMPACT`: janela estreita;
- `REGULAR`: janela normal.

O metodo `fromWidth(...)` decide o breakpoint com base na largura.

### `Responsive`

**Ficheiro:** `school/ui/responsive/Responsive.java`

Interface para componentes que reagem a mudancas de tamanho.

Tem o metodo:

```java
void onBreakpoint(Breakpoint breakpoint);
```

### `Palette`

**Ficheiro:** `school/ui/theme/Palette.java`

Classe central com as cores da aplicacao.

Evita espalhar cores diretamente pelo codigo.

### `ThemeInstaller`

**Ficheiro:** `school/ui/theme/ThemeInstaller.java`

Instala o tema visual da aplicacao.

### O que faz

- Tenta usar o Look and Feel `Nimbus`.
- Define fonte base.
- Define cores globais do Swing.
- Ajusta tabelas, scrollbars e campos de texto.

### `Ui`

**Ficheiro:** `school/ui/util/Ui.java`

Classe utilitaria para mensagens e tratamento de erros.

### O que faz

- Mostra mensagens de erro.
- Mostra mensagens de informacao.
- Executa acoes com `runGuarded(...)`.
- Captura `ValidationException`, `NumberFormatException` e erros inesperados.

Assim, a UI nao precisa repetir `try/catch` em todos os botoes.

---

## 10. Paginas principais (`views`)

### `DashboardView`

**Ficheiro:** `school/ui/views/DashboardView.java`

Pagina inicial da aplicacao.

Mostra cartoes com:

- numero de alunos;
- numero de professores;
- numero de cursos;
- numero de matriculas ativas.

Usa `StatCard` e `ResponsiveGridPanel`.

### `StudentsView`

**Ficheiro:** `school/ui/views/StudentsView.java`

Pagina de gestao de alunos.

### O que faz

- Lista alunos numa tabela.
- Permite pesquisar.
- Permite criar aluno.
- Permite editar aluno.
- Permite apagar aluno.
- Permite abrir perfil do aluno.
- Abre o perfil com duplo clique na tabela.

Usa `StudentTableModel`, `StudentDialog` e `StudentProfileDialog`.

### `TeachersView`

**Ficheiro:** `school/ui/views/TeachersView.java`

Pagina de gestao de professores.

### O que faz

- Lista professores.
- Permite pesquisar.
- Permite criar, editar e apagar professores.

Usa `TeacherTableModel` e `TeacherDialog`.

### `CoursesView`

**Ficheiro:** `school/ui/views/CoursesView.java`

Pagina de gestao de cursos.

### O que faz

- Lista cursos.
- Permite pesquisar.
- Permite criar, editar e apagar cursos.

Usa `CourseTableModel` e `CourseDialog`.

### `EnrollmentsView`

**Ficheiro:** `school/ui/views/EnrollmentsView.java`

Pagina de gestao de matriculas.

### O que faz

- Lista matriculas.
- Permite matricular aluno num curso.
- Permite alterar estado da matricula.
- Permite alterar nota.

Usa `EnrollmentTableModel` e `EnrollDialog`.

### `UsersView`

**Ficheiro:** `school/ui/views/UsersView.java`

Pagina de gestao de utilizadores.

So aparece para utilizadores com perfil `ADMIN`.

### O que faz

- Lista utilizadores.
- Permite pesquisar utilizadores.
- Permite criar utilizador.
- Permite alterar role.
- Permite redefinir palavra-passe.
- Permite apagar utilizador.

Usa `AuthService`, `UserTableModel` e `UserDialog`.

---

## 11. Helpers de cabecalho das paginas

### `PageHeader`

**Ficheiro:** `school/ui/views/common/PageHeader.java`

Cria o cabecalho padrao das paginas.

Inclui:

- titulo;
- subtitulo;
- area de botoes/acesso rapido.

### `PageHeaderActions`

**Ficheiro:** `school/ui/views/common/PageHeaderActions.java`

Procura e devolve o painel de acoes criado por `PageHeader`.

Isto permite que cada view adicione botoes ao cabecalho sem recriar a estrutura.

---

## 12. Dialogos (`views/dialogs`)

### `StudentDialog`

**Ficheiro:** `school/ui/views/dialogs/StudentDialog.java`

Dialogo para criar ou editar aluno.

Campos:

- primeiro nome;
- ultimo nome;
- email;
- telefone;
- data de nascimento.

Chama `createStudent(...)` ou `updateStudent(...)` no `SchoolService`.

### `TeacherDialog`

**Ficheiro:** `school/ui/views/dialogs/TeacherDialog.java`

Dialogo para criar ou editar professor.

Campos:

- primeiro nome;
- ultimo nome;
- email;
- telefone;
- area/disciplina.

Chama `createTeacher(...)` ou `updateTeacher(...)`.

### `CourseDialog`

**Ficheiro:** `school/ui/views/dialogs/CourseDialog.java`

Dialogo para criar ou editar curso.

Campos:

- nome;
- carga horaria;
- descricao.

Chama `createCourse(...)` ou `updateCourse(...)`.

### `EnrollDialog`

**Ficheiro:** `school/ui/views/dialogs/EnrollDialog.java`

Dialogo para matricular um aluno num curso.

Mostra duas comboboxes:

- alunos;
- cursos.

Ao guardar, chama `service.enroll(studentId, courseId)`.

### `UserDialog`

**Ficheiro:** `school/ui/views/dialogs/UserDialog.java`

Dialogo para criar ou editar utilizador.

Campos:

- username;
- role;
- palavra-passe.

Quando edita um utilizador, permite alterar a role e, opcionalmente, redefinir a palavra-passe.

### `StudentProfileDialog`

**Ficheiro:** `school/ui/views/dialogs/StudentProfileDialog.java`

Dialogo de perfil completo do aluno.

### O que mostra

- avatar do aluno;
- nome e id;
- email;
- telefone;
- data de nascimento;
- botoes para horario e resultados;
- tabela de notas por disciplina;
- cartoes com media, media ponderada, notas, aprovacoes, reprovacoes e total de disciplinas.

Tambem permite clicar nos cartoes para abrir detalhes em `StudentMetricDialog`.

### `StudentResultsDialog`

**Ficheiro:** `school/ui/views/dialogs/StudentResultsDialog.java`

Mostra uma tabela com os resultados/notas do aluno.

Usa:

- `StudentReport`;
- `StudentGradesTableModel`.

### `StudentMetricDialog`

**Ficheiro:** `school/ui/views/dialogs/StudentMetricDialog.java`

Mostra detalhes de uma metrica do boletim do aluno.

Exemplos:

- media;
- media ponderada;
- aprovacoes;
- reprovacoes;
- notas;
- todas as disciplinas.

### `StudentMetricDialog.Metric`

Enum interno que define qual metrica vai ser mostrada.

Valores:

- `AVERAGE`;
- `WEIGHTED_AVERAGE`;
- `PASSED`;
- `FAILED`;
- `GRADED`;
- `ALL_DISCIPLINES`.

### Classes internas de `StudentMetricDialog`

- `AverageModel`: tabela apenas com disciplinas que entram na media.
- `WeightedAverageModel`: tabela com carga horaria e calculo nota vezes carga.
- `ResultModel`: tabela filtrada por aprovados ou reprovados.
- `BoletimModel`: tabela geral do boletim, com ou sem filtro de notas.

Estas classes existem apenas para preparar tabelas diferentes dentro do dialogo de metricas.

### `StudentScheduleDialog`

**Ficheiro:** `school/ui/views/dialogs/StudentScheduleDialog.java`

Mostra o calendario/horario semanal do aluno.

### O que faz

- Pede ao `SchoolService` o horario do aluno.
- Se nao houver aulas, mostra mensagem vazia.
- Se houver aulas, cria uma tabela de segunda a sexta.
- Divide o dia em blocos de 30 minutos.
- Pinta blocos de aulas com cores diferentes por curso.
- Mostra tooltip com informacao da aula.

### Classes internas de `StudentScheduleDialog`

- `ScheduleTableModel`: transforma aulas em uma grelha por dia/hora.
- `ScheduleCellRenderer`: desenha cada celula do horario.
- `HeaderRenderer`: desenha o cabecalho dos dias da semana.
- `Cell`: representa o conteudo visual de uma celula do horario.

Estas classes ficam internas porque so fazem sentido dentro do dialogo de horario.

---

## 13. Modelos de tabela (`views/tables`)

As classes `TableModel` transformam objetos Java em linhas e colunas para `JTable`.

### `StudentTableModel`

**Ficheiro:** `school/ui/views/tables/StudentTableModel.java`

Mostra alunos em tabela.

Colunas:

- ID;
- nome;
- email;
- telefone;
- nascimento.

### `TeacherTableModel`

**Ficheiro:** `school/ui/views/tables/TeacherTableModel.java`

Mostra professores em tabela.

Colunas:

- ID;
- nome;
- email;
- telefone;
- area.

### `CourseTableModel`

**Ficheiro:** `school/ui/views/tables/CourseTableModel.java`

Mostra cursos em tabela.

Colunas:

- ID;
- nome;
- carga horaria;
- descricao.

### `EnrollmentTableModel`

**Ficheiro:** `school/ui/views/tables/EnrollmentTableModel.java`

Mostra matriculas em tabela.

Colunas:

- ID;
- aluno;
- curso;
- estado;
- nota;
- data.

Tambem usa `SchoolService` para converter `studentId` em nome do aluno e `courseId` em nome do curso.

### `StudentGradesTableModel`

**Ficheiro:** `school/ui/views/tables/StudentGradesTableModel.java`

Mostra notas de um aluno por disciplina.

Colunas:

- disciplina;
- carga horaria;
- nota;
- resultado;
- estado;
- data.

Tambem calcula texto como "Aprovado", "Reprovado", "Em curso", "Sem nota" ou "Cancelado".

### `UserTableModel`

**Ficheiro:** `school/ui/views/tables/UserTableModel.java`

Mostra utilizadores em tabela.

Colunas:

- utilizador;
- role.

---

## 14. Classes utilitarias (`util`)

### `DefaultSchedules`

**Ficheiro:** `school/util/DefaultSchedules.java`

Gera horarios default para um curso.

### O que faz

- Recebe `courseId`.
- Usa o `hashCode` do id para escolher dois blocos de aula.
- Cria duas sessoes de 2 horas.
- Garante que o mesmo curso tem sempre o mesmo horario default.

### `DefaultSchedules.Slot`

Record interno que guarda:

- dia;
- hora de inicio.

Serve apenas para montar os horarios default.

### `Ids`

**Ficheiro:** `school/util/Ids.java`

Gera identificadores aleatorios com prefixo.

Exemplos:

- `STU-...` para alunos;
- `TEA-...` para professores;
- `CRS-...` para cursos;
- `ENR-...` para matriculas.

Usa `SecureRandom` e um alfabeto sem caracteres ambiguos.

### `PasswordHasher`

**Ficheiro:** `school/util/PasswordHasher.java`

Classe responsavel por criar e verificar hashes de palavra-passe.

### O que faz

- Gera salt aleatorio.
- Cria hash com PBKDF2-HMAC-SHA256.
- Guarda salt e hash em Base64.
- Verifica se uma palavra-passe introduzida corresponde ao hash guardado.

### `PasswordHasher.Hash`

Record interno que guarda:

- `saltBase64`;
- `hashBase64`.

E devolvido quando uma palavra-passe nova e criada.

---

## 15. Como as classes trabalham juntas

### Fluxo de login

1. `App` inicia a aplicacao.
2. `ThemeInstaller` instala o tema.
3. `SchoolDataStore` carrega os dados.
4. `LoginDialog` pede credenciais.
5. `AuthService` valida utilizador e palavra-passe.
6. Se o login for valido, `AppFrame` abre.

### Fluxo de criar aluno

1. `StudentsView` mostra a lista de alunos.
2. O utilizador clica em "Novo".
3. `StudentDialog` abre.
4. Ao guardar, chama `SchoolService.createStudent(...)`.
5. `SchoolService` delega para `StudentCrudService`.
6. `StudentCrudService` valida e cria `Student`.
7. `SchoolDataStore` guarda os dados.
8. `StudentTableModel` atualiza a tabela.

### Fluxo de matricular aluno

1. `EnrollmentsView` abre o dialogo `EnrollDialog`.
2. O utilizador escolhe aluno e curso.
3. `SchoolService.enroll(...)` e chamado.
4. `EnrollmentManagementService` valida se aluno e curso existem.
5. O servico impede matricula ativa duplicada.
6. Cria `Enrollment`.
7. Guarda no `SchoolDataStore`.

### Fluxo de perfil do aluno

1. `StudentsView` abre `StudentProfileDialog`.
2. `StudentProfileDialog` pede relatorio ao `SchoolService`.
3. `SchoolService` chama `StudentReportService`.
4. `StudentReportService` calcula notas, medias e aprovacoes.
5. `StudentGradesTableModel` mostra as disciplinas.
6. Cartoes `StatCard` mostram as metricas.
7. Clicar num cartao abre `StudentMetricDialog`.

### Fluxo de horario do aluno

1. `StudentProfileDialog` abre `StudentScheduleDialog`.
2. `StudentScheduleDialog` pede horario ao `SchoolService`.
3. `SchoolService` chama `StudentScheduleService`.
4. O servico gera linhas `StudentScheduleRow`.
5. `ScheduleTableModel` transforma as linhas numa grelha.
6. `ScheduleCellRenderer` desenha os blocos coloridos do horario.

---

## 16. Resumo para apresentacao

Uma forma simples de explicar o projeto:

> As classes `model` representam os dados da escola.  
> As classes `persistence` guardam e carregam esses dados.  
> As classes `service` aplicam as regras de negocio.  
> As classes `ui` mostram a aplicacao ao utilizador.  
> As classes `util` ajudam com tarefas repetidas, como ids, senhas e horarios default.

A classe `SchoolService` funciona como fachada: a interface fala com ela, e ela distribui o trabalho pelos servicos especializados.

Isto demonstra bem Programacao Orientada a Objetos, porque cada classe tem uma responsabilidade clara e o sistema fica mais facil de manter.
