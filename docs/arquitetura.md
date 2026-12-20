# Arquitetura

O Bastidoor é uma API REST em arquitetura hexagonal (ports and adapters), num módulo Maven só, com a estrutura de pacotes do [buckpal](https://github.com/thombergs/buckpal). Este documento descreve como o sistema está hoje. O porquê de cada escolha está nos [ADRs](adr/README.md).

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
        REST["REST controllers<br/>@WebAdapter"]
    end
    subgraph CORE["Núcleo (application)"]
        PIN[["Portas de entrada<br/>AdiarTarefaUseCase"]]
        SVC["Serviços<br/>AdiarTarefaService @UseCase"]
        DOM["Modelo<br/>Tarefa, Evento, Pessoa"]
        POUT[["Portas de saída<br/>TarefaRepository"]]
    end
    subgraph OUT["Adapters de saída"]
        JPA["JPA + Flyway<br/>@PersistenceAdapter"]
    end
    REST -->|chama| PIN
    SVC -.->|implementa| PIN
    SVC --> DOM
    SVC -->|usa| POUT
    JPA -.->|implementa| POUT
```

## Pacotes

```
com.znsk.bastidoor
├── adapter
│   ├── in/web                 controllers, DTOs, erros, segurança
│   └── out/persistence        entidades JPA, repositórios, adapters de persistência
├── application
│   ├── domain
│   │   ├── model              entidades e value objects com as regras
│   │   └── service            serviços @UseCase, um por caso de uso
│   └── port
│       ├── in                 interfaces dos casos de uso e comandos
│       └── out                o que o núcleo precisa de fora
├── common                     @UseCase, @WebAdapter, @PersistenceAdapter
└── BastidoorApplication
```

Cada pacote ganha um subpacote por assunto, como `application.port.in.tarefa`.

| Pacote | Pode usar | Não pode usar |
| --- | --- | --- |
| `application.domain.model` | JDK | Spring, JPA, Jackson, serviços, portas, adapters |
| `application.domain.service` | modelo, portas, `@UseCase`, `@Transactional` | adapters, JPA, Spring Data |
| `application.port` | modelo | adapters, JPA, Spring Data |
| `adapter.in.web` | portas de entrada, Spring Web, Validation, Security | `adapter.out` |
| `adapter.out.persistence` | portas de saída, modelo, Spring Data JPA | `adapter.in` |

Num módulo só, o compilador não barra uma dependência errada. Quem barra é o [`ArquiteturaTest`](../src/test/java/com/znsk/bastidoor/ArquiteturaTest.java), com ArchUnit, que roda em todo `./mvnw verify` e diz qual regra e qual classe quebrou.

## Onde colocar cada coisa

| Preciso de | Vai em |
| --- | --- |
| Uma regra de negócio | Método no modelo: `application.domain.model.<assunto>` |
| Um caso de uso novo | Porta e comando em `application.port.in.<assunto>`, serviço com `@UseCase` em `application.domain.service.<assunto>` |
| Algo que o núcleo precisa de fora | Porta em `application.port.out.<assunto>` |
| Um endpoint | Controller com `@WebAdapter` e DTOs em `adapter.in.web.<assunto>` |
| Uma tabela ou consulta | Migração em `src/main/resources/db/migration`, entidade e adapter com `@PersistenceAdapter` em `adapter.out.persistence.<assunto>` |
| Uma regra de arquitetura nova | Uma regra no `ArquiteturaTest` |

## O caminho de uma requisição

Adiar uma tarefa, de ponta a ponta:

```mermaid
sequenceDiagram
    participant C as TarefaController
    participant S as AdiarTarefaService (@Transactional)
    participant R as TarefaRepository
    participant D as Tarefa
    C->>S: adiar(AdiarTarefaCommand)
    S->>R: buscarPorId(id)
    S->>D: adiar(novoPrazo, motivo, agora, limite)
    D-->>S: ok ou PrazoInvalidoException
    S->>R: salvar(tarefa)
    S-->>C: TarefaAdiada
```

O controller só traduz HTTP em comando. O serviço orquestra. Quem decide se o adiamento vale é a `Tarefa`.
