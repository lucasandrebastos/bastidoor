# Arquitetura

O Bastidoor é uma API REST em arquitetura hexagonal (ports and adapters), dividida em módulos Maven. Este documento descreve como o sistema está hoje. O porquê de cada escolha está nos [ADRs](adr/README.md).

## Visão geral

```mermaid
flowchart LR
    U["Membro do coletivo"] -->|HTTPS, senha do coletivo| API["API Bastidoor"]
    F["Front do calendário (futuro)"] -.-> API
    API --> DB[("PostgreSQL")]
```

## O hexágono

O núcleo guarda as regras e não conhece o mundo de fora. Ele declara o que oferece (portas de entrada) e o que precisa (portas de saída). Os adapters ligam essas portas às tecnologias.

```mermaid
flowchart LR
    subgraph IN["Adapters de entrada"]
        REST["REST controllers"]
    end
    subgraph CORE["Núcleo"]
        PIN[["Portas de entrada<br/>AdiarTarefaUseCase"]]
        SVC["Serviços<br/>AdiarTarefaService"]
        DOM["Domínio<br/>Tarefa, Evento, Pessoa"]
        POUT[["Portas de saída<br/>TarefaRepository, Transacao"]]
    end
    subgraph OUT["Adapters de saída"]
        JPA["JPA + Flyway"]
    end
    REST -->|chama| PIN
    SVC -.->|implementa| PIN
    SVC --> DOM
    SVC -->|usa| POUT
    JPA -.->|implementa| POUT
```

## Módulos

```mermaid
flowchart BT
    application --> domain
    web["adapter-in-web"] --> application
    persistence["adapter-out-persistence"] --> application
    bootstrap --> web
    bootstrap --> persistence
```

| Módulo | Contém | Pode usar | Não pode usar |
| --- | --- | --- | --- |
| `bastidoor-domain` | Entidades, value objects, regras | JDK | Qualquer framework |
| `bastidoor-application` | Portas de entrada e saída, serviços | JDK, domain | Spring, JPA, adapters |
| `bastidoor-adapter-in-web` | Controllers, DTOs, tratamento de erro, segurança | application, Spring Web, Validation, Security | persistence |
| `bastidoor-adapter-out-persistence` | Entidades JPA, repositórios, migrações Flyway | application, Spring Data JPA, Flyway, PostgreSQL | web |
| `bastidoor-bootstrap` | `@SpringBootApplication`, registro dos beans, testes ponta a ponta | todos | — |

## Onde colocar cada coisa

| Preciso de | Vai em |
| --- | --- |
| Uma regra de negócio | Método no domínio: `domain.<assunto>` |
| Um caso de uso novo | Porta e comando em `application.<assunto>.port.in`, serviço em `application.<assunto>` |
| Algo que o núcleo precisa de fora | Porta em `application.<assunto>.port.out` |
| Um endpoint | Controller e DTOs em `adapter.in.web.<assunto>` |
| Uma tabela ou consulta | Migração em `db/migration`, entidade e adapter em `adapter.out.persistence.<assunto>` |
| Registrar um serviço como bean | `CasosDeUsoConfig` no bootstrap |

## O caminho de uma requisição

Adiar uma tarefa, de ponta a ponta:

```mermaid
sequenceDiagram
    participant C as TarefaController
    participant S as AdiarTarefaService
    participant T as Transacao
    participant R as TarefaRepository
    participant D as Tarefa
    C->>S: adiar(AdiarTarefaCommand)
    S->>T: executar(...)
    T->>R: buscarPorId(id)
    T->>D: adiar(novoPrazo, motivo, agora, limite)
    D-->>T: ok ou PrazoInvalidoException
    T->>R: salvar(tarefa)
    S-->>C: TarefaAdiada
```

O controller só traduz HTTP em comando. O serviço orquestra. Quem decide se o adiamento vale é a `Tarefa`.
