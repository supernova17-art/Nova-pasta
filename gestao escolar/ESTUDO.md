# Guia de Estudo (Visão por Classes)

Este documento descreve **o papel de cada classe** do projeto e como elas se ligam.

## Fluxo principal (arranque)

1. `com.novapasta.school.App`
   - Instala o tema, cria `SchoolDataStore` e serviços, abre o `LoginDialog` e depois a janela `AppFrame`.
2. `com.novapasta.school.ui.LoginDialog`
   - Pede utilizador/palavra‑passe e chama `AuthService.authenticate(...)`.
3. `com.novapasta.school.ui.AppFrame`
   - Janela principal (sidebar + topbar + páginas). Troca as páginas com `CardLayout` usando `Routes`.

## Camadas (arquitetura simples)

- **model**: entidades imutáveis (Aluno, Curso, etc.) serializáveis.
- **persistence**: carrega/guarda `SchoolData` em disco (`data/school.dat`) e gera dados de demonstração.
- **service**: regras/validações e operações (CRUD, relatórios, horários).
- **ui**: interface Swing (views, dialogs, componentes, tema).
- **util**: utilitários (ids, hash de password, horários default).

---

## `com.novapasta.school`

- `App`
  - Ponto de entrada (`main`). Inicializa tema, dados e abre UI.

## `com.novapasta.school.model`

- `Student`
  - Entidade do aluno (id, nome, contactos, data nascimento).
- `Teacher`
  - Entidade do professor (id, nome, contactos, área/disciplinas).
- `Course`
  - Entidade do curso (id, nome, descrição, carga horária).
- `CourseSession`
  - Um bloco de horário (dia, hora início/fim) associado a um curso.
- `Enrollment`
  - Matrícula: liga aluno ↔ curso, com data, estado e nota opcional.
- `EnrollmentStatus`
  - Estados de matrícula: `ACTIVE`, `COMPLETED`, `CANCELED`.
- `User`
  - Utilizador do sistema (username, hash/salt da password, role).
- `Role`
  - Perfil (`ADMIN` / `STAFF`) usado para permissões na UI.

## `com.novapasta.school.persistence`

- `SchoolData`
  - Estrutura em memória com Maps de alunos/professores/cursos/matrículas/utilizadores e horários.
- `SchoolDataStore`
  - Lê/escreve `SchoolData` no ficheiro.
  - Mantém cache e gera dados de demonstração (inclui admin, matrículas e notas) para o sistema não arrancar vazio.

## `com.novapasta.school.service`

- `SchoolService`
  - Serviço “principal” do domínio escolar (CRUD de alunos/professores/cursos, matrículas, notas, relatórios e horários).
  - Persistência: altera `SchoolData` via `SchoolDataStore.load()` e confirma com `save()`.
- `AuthService`
  - Autenticação e gestão de utilizadores (criar, apagar, mudar role, repor password).
- `ValidationException`
  - Erro de validação da camada de serviço; a UI apanha e mostra ao utilizador.

## `com.novapasta.school.service.report`

- `StudentReport`
  - DTO agregado de um relatório do aluno (linhas + contadores + médias).
- `StudentReportRow`
  - Linha do relatório por curso (nome, carga horária, estado, nota, data).

## `com.novapasta.school.service.schedule`

- `StudentScheduleRow`
  - Linha do horário do aluno (curso + dia + horas).

## `com.novapasta.school.ui`

- `AppFrame`
  - Janela principal; contém sidebar/topbar e um `CardLayout` para as páginas.
- `LoginDialog`
  - Diálogo modal de login.
- `Routes`
  - Constantes de rotas/chaves do `CardLayout`.

## `com.novapasta.school.ui.components`

- `Sidebar`
  - Menu lateral com botões para navegar entre views (depende do `Role`).
- `TopBar`
  - Barra superior com utilizador e ações (compactar menu / logout).
- `NavButton`
  - Botão estilizado para navegação (ativo/compacto).
- `ModernButton`
  - Botão estilizado (variantes: primary/secondary/ghost/danger).
- `Avatar`
  - Desenha iniciais/“avatar” do utilizador/aluno.
- `StatCard`
  - Cartão para mostrar um número (contadores do dashboard e métricas).
- `ResponsiveGridPanel`
  - Layout em grelha que se ajusta à largura (cards no dashboard).

## `com.novapasta.school.ui.paint`

- `RoundedPanel`
  - Painel “card” com cantos arredondados e borda.
- `GradientPanel`
  - Painel com fundo em gradiente.

## `com.novapasta.school.ui.responsive`

- `Breakpoint`
  - “Tamanhos” da janela (compacto/regular) usados para ajustar layout.
- `Responsive`
  - Interface para views reagirem a `Breakpoint`.

## `com.novapasta.school.ui.theme`

- `Palette`
  - Cores base do tema.
- `ThemeInstaller`
  - Configura Look & Feel e defaults do Swing (chamado no arranque).

## `com.novapasta.school.ui.util`

- `Ui`
  - Helpers para mostrar mensagens e executar ações com tratamento de erros (`runGuarded`).

## `com.novapasta.school.ui.views`

- `DashboardView`
  - Página inicial com contadores (alunos/professores/cursos/matrículas ativas).
- `StudentsView`
  - Página de alunos (pesquisa + tabela + ações: novo/editar/perfil/apagar).
- `TeachersView`
  - Página de professores (pesquisa + tabela + ações: novo/editar/apagar).
- `CoursesView`
  - Página de cursos (pesquisa + tabela + ações: novo/editar/apagar).
- `EnrollmentsView`
  - Página de matrículas (tabela + ações: matricular / estado / nota).
- `UsersView`
  - Página de utilizadores (admin) com pesquisa + tabela + ações.

## `com.novapasta.school.ui.views.common`

- `PageHeader`
  - Constrói o cabeçalho padrão de uma página (título/subtítulo + painel de ações).
- `PageHeaderActions`
  - Obtém o painel de ações criado pelo `PageHeader` (para adicionar botões).

## `com.novapasta.school.ui.views.dialogs`

- `StudentDialog`
  - Diálogo de criar/editar aluno.
- `TeacherDialog`
  - Diálogo de criar/editar professor.
- `CourseDialog`
  - Diálogo de criar/editar curso.
- `EnrollDialog`
  - Diálogo para criar matrícula (inscrever aluno num curso).
- `StudentProfileDialog`
  - “Perfil do aluno”: mostra dados, métricas, notas e acesso a resultados/horário.
- `StudentResultsDialog`
  - Lista resultados/notas do aluno numa tabela.
- `StudentScheduleDialog`
  - Mostra o horário do aluno (grade semanal por hora/dia).
- `StudentMetricDialog`
  - Mostra métricas agregadas (médias, totais) do aluno.
- `UserDialog`
  - Diálogo de criar/editar utilizador (role, password, etc.).

## `com.novapasta.school.ui.views.tables`

- `StudentTableModel`
  - TableModel para tabela de alunos.
- `TeacherTableModel`
  - TableModel para tabela de professores.
- `CourseTableModel`
  - TableModel para tabela de cursos.
- `EnrollmentTableModel`
  - TableModel para tabela de matrículas (faz lookups de nomes via `SchoolService`).
- `StudentGradesTableModel`
  - TableModel para notas/resultados por disciplina (baseado em `StudentReportRow`).
- `UserTableModel`
  - TableModel para tabela de utilizadores.

## `com.novapasta.school.util`

- `Ids`
  - Gera IDs (ex.: `STU-...`, `CRS-...`) com parte aleatória.
- `PasswordHasher`
  - Hash/verify de passwords com PBKDF2 + salt.
- `DefaultSchedules`
  - Gera horários default determinísticos para cursos (usado no demo).

