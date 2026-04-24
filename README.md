# Sistema de Gestao de Escolas (Java + Swing)

Aplicacao desktop em Java Swing com UI moderna (estilo website), cores vibrantes e layout adaptavel ao tamanho da janela.

## Estrutura simples (pasta unica)
- `school/` codigo fonte completo
- `run.ps1` build/run
- `README.md` guia rapido
- `RELATORIO_PROJETO.md` relatorio academico
- `.gitignore` ignores do projeto

## Decomposicao POO (UC)
A camada `service` foi decomposta por responsabilidade:
- `SchoolService` (fachada/orquestracao)
- `StudentCrudService`
- `TeacherCrudService`
- `CourseCrudService`
- `EnrollmentManagementService`
- `StudentScheduleService`
- `StudentReportService`
- `EntityValidation` (validacoes reutilizaveis)

Isto aplica boas praticas de POO: responsabilidade unica, composicao e baixo acoplamento.

## Requisitos
- Java 21+ (testado com Java 25)

## Executar (Windows PowerShell)
- Compilar: `./run.ps1 build`
- Rodar: `./run.ps1 run`

## Login padrao
- Utilizador: `admin`
- Palavra-passe: `admin`

Dados guardados em `data/school.dat` (serializacao Java).

Nota: por defeito, se existirem poucos dados, o sistema gera automaticamente dados de demonstracao (229 alunos, ~28 professores, ~14 cursos, ~200 matriculas). Para voltar a vazio, apaga a pasta `data/`.
