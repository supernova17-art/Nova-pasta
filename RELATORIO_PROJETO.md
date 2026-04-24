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

## 7. Persistencia e Dados de Demonstracao
`SchoolDataStore` garante:
- carregamento/gravacao com cache em memoria
- criacao automatica do utilizador `admin`
- geracao de dados de demonstracao quando necessario:
  - alunos
  - professores
  - cursos
  - matriculas e notas

Isto facilita demonstracao e testes funcionais sem configuracao manual extensa.

## 8. Qualidade, Validacao e Testes
- O projeto foi recompilado com sucesso apos a refatoracao (`./run.ps1 build`).
- A API publica de `SchoolService` foi mantida para nao quebrar a UI.
- Foram adicionados comentarios/Javadocs no codigo para apoiar explicacao em contexto de UC.

Nota: atualmente a validacao principal foi feita por build e verificacao funcional manual da aplicacao.

## 9. Dificuldades e Decisoes Tecnicas
- Maior desafio: decompor a logica sem quebrar o comportamento da interface.
- Decisao principal: usar `SchoolService` como fachada para preservar compatibilidade.
- Resultado: ganho de manutenibilidade sem alterar fluxos principais da aplicacao.

## 10. Melhorias Futuras
- Criar testes automatizados (unitarios e integracao) para os servicos.
- Introduzir interfaces para facilitar mock/stub em testes.
- Evoluir persistencia para formato mais robusto (ex.: base de dados).
- Melhorar tratamento de erros de IO e logging estruturado.
- Adicionar controlo de autorizacao por perfil em mais operacoes da UI.

## 11. Conclusao
O projeto cumpre os objetivos da UC ao demonstrar aplicacao pratica de POO num sistema funcional.  
A refatoracao melhorou significativamente a organizacao interna, mantendo todas as funcionalidades e tornando o codigo mais claro para manutencao, evolucao e apresentacao academica.
