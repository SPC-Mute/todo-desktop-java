# todo-desktop-java

Gerenciador de tarefas desktop em Java (Swing), com persistencia local em JSON, filtros, busca e estatisticas.

## Tecnologias

- Java 17
- Swing (interface grafica nativa do JDK)
- Gson (persistencia em JSON)
- Maven
- JUnit 5

## Pre-requisitos

- Java 17 ou superior
- Maven 3.9+ (ou use o Maven Wrapper de sua preferencia)

---

## Build e execucao

```bash
# Compilar e rodar os testes
mvn test

# Gerar o jar executavel (com todas as dependencias embutidas)
mvn package

# Executar a aplicacao
java -jar target/todo-desktop.jar
```

Os dados sao salvos automaticamente em `~/.todo-desktop/tasks.json` a cada alteracao (criar, editar, excluir ou mudar status).

---

## Funcionalidades

- Criar, editar e excluir tarefas
- Campos: titulo, descricao, categoria, prioridade (Baixa/Media/Alta), status (Pendente/Em andamento/Concluida) e data de vencimento
- Marcar tarefa como concluida com um clique
- Deteccao automatica de tarefas atrasadas (vencimento no passado e ainda nao concluidas)
- Busca por titulo/descricao e filtros por status, prioridade, categoria e "somente atrasadas"
- Painel de estatisticas (total, pendentes, em andamento, concluidas, atrasadas)
- Persistencia automatica em arquivo JSON local, sem necessidade de banco de dados

---

## Estrutura do projeto

```
src/main/java/com/spcmute/todoapp/
├── Main.java                  # ponto de entrada
├── model/                     # Task, Priority, TaskStatus
├── repository/                 # persistencia em JSON (Gson) + adapters de data
├── service/                   # regras de negocio (TaskService, filtros, estatisticas)
└── ui/                        # Swing: MainFrame, TaskDialog, TaskTableModel, StatsPanel
```

---

## Testes

```bash
mvn test
```

Cobertura de testes:
- `TaskServiceTest`: validacao de titulo, CRUD, filtros, deteccao de atraso e estatisticas (repositorio em memoria, sem I/O)
- `JsonTaskRepositoryTest`: round-trip de serializacao/deserializacao em arquivo temporario, incluindo `LocalDate`/`LocalDateTime`
