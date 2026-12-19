# Plano de implementação da fase 1

Este plano guia a construção da fase 1 do Bastidoor em arquitetura hexagonal (ports and adapters). Ele é um roteiro de estudo: você escreve o código, etapa por etapa, e ao fim de cada etapa pede uma revisão. Cada etapa diz qual conceito do padrão ela fixa, o que construir, como saber que terminou e uma pergunta para pensar antes de seguir.

## Decisões já tomadas

| Tema | Decisão |
| --- | --- |
| Entrega | Só API REST na fase 1. O front do calendário vira outro adapter de entrada depois |
| Fronteiras | Multi-módulo Maven: o compilador impede o domínio de depender de Spring ou JPA |
| Modo de trabalho | Você implementa, o plano guia, e cada etapa termina com revisão |
| Prazo × evento | O prazo da tarefa de um evento é, por padrão, a data do evento, e nunca passa dela |
| Ícone no calendário | Iniciais e uma cor derivada do id. Foto fica para depois |
| Adiar e deletar | Cada mudança de prazo vira histórico. Deletar é lógico (`removida_em`) |
| Escopo | Núcleo primeiro (pessoa, membro, local, evento, tarefa, calendário). Line-up e lançamento no fim, replicando o padrão |
| Menções | Qualquer pessoa pode ser mencionada, membro ou não |
| Testes | Primeiro o teste no domínio e nos casos de uso. Nos adapters, teste junto com o código |
| Listagens | Sem paginação na fase 1. Período ou evento obrigatório, mais filtros |
| Repositório | GitHub, com a `main` protegida, uma branch e um PR por etapa, e CI rodando `./mvnw verify` |

Stack, já no `pom.xml`: Java 21, Spring Boot 4.2 (Web MVC, Validation, Security, Data JPA, Actuator), Flyway, PostgreSQL, Lombok, Testcontainers e Docker Compose.

## 1. Os conceitos, aplicados ao Bastidoor

A ideia central: **o núcleo (domínio e casos de uso) não conhece o mundo de fora**. Ele declara o que oferece (portas de entrada) e o que precisa (portas de saída). Os adapters ligam essas portas a tecnologias concretas. As dependências sempre apontam para dentro.

```mermaid
flowchart LR
    subgraph IN["Adapters de entrada (driving)"]
        REST["REST controllers"]
        SEC["Spring Security"]
    end
    subgraph CORE["Hexágono"]
        PIN[["Portas de entrada<br/>AdiarTarefaUseCase"]]
        SVC["Serviços de aplicação<br/>AdiarTarefaService"]
        DOM["Domínio<br/>Tarefa, Evento, Pessoa"]
        POUT[["Portas de saída<br/>TarefaRepository, Transacao"]]
    end
    subgraph OUT["Adapters de saída (driven)"]
        JPA["JPA + Flyway + PostgreSQL"]
    end
    REST -->|chama| PIN
    SVC -.->|implementa| PIN
    SVC --> DOM
    SVC -->|usa| POUT
    JPA -.->|implementa| POUT
```

| Peça | O que é | Exemplo no Bastidoor | Mora em |
| --- | --- | --- | --- |
| Domínio | Entidades, value objects e regras. Java puro | `Tarefa.adiar(...)`, `Prazo`, `NomeArtistico` | `bastidoor-domain` |
| Porta de entrada | Interface que descreve um caso de uso, com seu comando | `AdiarTarefaUseCase`, `AdiarTarefaCommand` | `bastidoor-application` |
| Serviço de aplicação | Implementa a porta de entrada: carrega, chama o domínio, salva | `AdiarTarefaService` | `bastidoor-application` |
| Porta de saída | Interface do que o núcleo precisa de fora | `TarefaRepository`, `CalendarioQuery`, `Transacao` | `bastidoor-application` |
| Adapter de entrada | Traduz o mundo para a porta de entrada | `TarefaController` (HTTP → comando) | `bastidoor-adapter-in-web` |
| Adapter de saída | Implementa a porta de saída com uma tecnologia | `TarefaPersistenceAdapter` (JPA) | `bastidoor-adapter-out-persistence` |
| Bootstrap | Monta tudo: cria os beans e liga portas a adapters | `CasosDeUsoConfig` | `bastidoor-bootstrap` |

Três consequências que você vai sentir no código:

1. **Três modelos para a mesma coisa.** `TarefaRequest` (web), `Tarefa` (domínio) e `TarefaJpaEntity` (persistência). Parece duplicação, mas cada um muda por um motivo diferente.
2. **O serviço não tem `@Service` nem `@Transactional`.** O módulo de aplicação nem enxerga o Spring. Quem registra o bean é o bootstrap.
3. **Teste do núcleo sem Spring e sem banco.** Os casos de uso são testados com adapters falsos em memória, que implementam as mesmas portas.

## 2. Estrutura de módulos

```
bastidoor/                               pom pai (packaging pom)
├── bastidoor-domain/                    Java puro, sem dependências
├── bastidoor-application/               portas e serviços; depende só de domain
├── bastidoor-adapter-in-web/            REST, validação, segurança; depende de application
├── bastidoor-adapter-out-persistence/   JPA, Flyway, PostgreSQL; depende de application
└── bastidoor-bootstrap/                 @SpringBootApplication, configuração, testes ponta a ponta
```

```mermaid
flowchart BT
    application --> domain
    web["adapter-in-web"] --> application
    persistence["adapter-out-persistence"] --> application
    bootstrap --> web
    bootstrap --> persistence
```

O web não depende do persistence, nem o contrário: um controller não tem como tocar numa entidade JPA.

| Módulo | Dependências de produção | Dependências de teste |
| --- | --- | --- |
| domain | nenhuma | JUnit, AssertJ |
| application | domain | JUnit, AssertJ |
| adapter-in-web | application, starter-webmvc, starter-validation, starter-security | starter-webmvc-test, starter-security-test |
| adapter-out-persistence | application, starter-data-jpa, starter-flyway, flyway-database-postgresql, postgresql | starter-data-jpa-test, starter-flyway-test, Testcontainers |
| bootstrap | os dois adapters, starter-actuator, docker-compose | Testcontainers, starter-actuator-test |

Convenções:

- Pacote base `com.znsk.bastidoor`, depois a camada e o assunto: `domain.tarefa`, `application.tarefa.port.in`, `application.tarefa.port.out`, `adapter.in.web.tarefa`, `adapter.out.persistence.tarefa`.
- Domínio e aplicação sem Lombok: use `record` para value objects e comandos. Lombok fica liberado nos adapters.
- `java.time.Clock` entra no núcleo sem porta: é JDK, não framework. O bootstrap fornece o `Clock` com fuso `America/Sao_Paulo`, e os testes usam `Clock.fixed(...)`.

| Tipo | Nome | Exemplo |
| --- | --- | --- |
| Porta de entrada (escrita) | `<Verbo><Coisa>UseCase` | `AdiarTarefaUseCase` |
| Porta de entrada (leitura) | `<Consultar\|Listar><Coisa>Query` | `ConsultarCalendarioQuery` |
| Comando | `<Verbo><Coisa>Command` (record, valida no construtor) | `AdiarTarefaCommand` |
| Serviço | `<Verbo><Coisa>Service` | `AdiarTarefaService` |
| Porta de saída | `<Coisa>Repository`, `<Coisa>Query`, nome da capacidade | `TarefaRepository`, `Transacao` |
| Adapter de saída | `<Coisa>PersistenceAdapter` | `TarefaPersistenceAdapter` |
| Fake de teste | `<Porta>EmMemoria` | `TarefaRepositoryEmMemoria` |

## 3. Regras de negócio da fase 1

Estas regras vão para `docs/dominio.md` na etapa 0, e os testes citam o código delas (`RN-03`).

| Código | Regra |
| --- | --- |
| RN-01 | Toda tarefa tem prazo. Se é de um evento, o prazo padrão é a data do evento |
| RN-02 | O prazo de uma tarefa de evento nunca passa da data do evento |
| RN-03 | Adiar leva o prazo para uma data posterior à atual, respeita a RN-02 e registra no histórico o prazo anterior, o novo, quando e o motivo |
| RN-04 | Tarefa feita ou removida não pode ser adiada |
| RN-05 | Concluir registra `concluida_em` com a data de hoje. Reabrir limpa |
| RN-06 | Remover é lógico: grava `removida_em`, e a tarefa some das listagens e do calendário |
| RN-07 | A situação do prazo é calculada: no prazo, vence hoje, atrasada, concluída no prazo ou concluída com atraso |
| RN-08 | O texto da tarefa menciona pessoas por um token como `@[DJ Fulano](pessoa:42)`. Toda pessoa mencionada precisa existir |
| RN-09 | Uma pessoa tem no máximo um membro |
| RN-10 | Só membro com status Ativo recebe tarefa ou evento. O que já estava com um membro que deixou de ser Ativo continua com ele até alguém reatribuir |
| RN-11 | A sprint de um evento começa na criação (`criado_em`) e termina na data do evento |
| RN-12 | Antecipar a data do evento puxa as tarefas abertas com prazo posterior para a nova data, e cada uma ganha uma linha no histórico com o motivo “evento antecipado” |
| RN-13 | Ocupação é o público realizado dividido pela capacidade do local, calculada na consulta |
| RN-14 | No calendário, cada responsável com entrega no dia aparece uma vez. O subícone mostra o status menos avançado entre as tarefas dele no dia (a fazer, depois fazendo, depois feita) |
| RN-15 | O status do evento avança um passo por vez (Ideia → Planejamento → Produção → Divulgação → Confirmado → Realizado) e pode voltar um passo para corrigir. Cancelado vale a partir de qualquer status antes de Realizado. Realizado e Cancelado são finais |
| RN-16 | Um evento pode ser criado com data no passado, para importar o histórico do Notion, mas nesse caso nasce Realizado ou Cancelado e não aceita tarefas abertas |

## 4. O que muda no modelo de dados

O `modelodedados.md` é atualizado na etapa 0 com estas mudanças, que saem das decisões acima:

- `criado_em` e `atualizado_em` em todas as tabelas, deixando de ser proposta. Em evento, `criado_em` é o início da sprint.
- `tarefa.prazo` passa a ser obrigatório, e entra `tarefa.removida_em`.
- Nova tabela `tarefa_historico_prazo`: `id`, `tarefa_id`, `prazo_anterior`, `prazo_novo`, `motivo`, `tipo` (adiamento ou antecipação por evento), `alterado_em`.
- Nova tabela `tarefa_mencao`: `tarefa_id` e `pessoa_id`, com chave composta. Ela é derivada do texto a cada salvamento e serve para buscar “tarefas em que fulano é mencionado”.
- Status, prioridade e áreas são gravados como código (`A_FAZER`, `URGENTE`) com `CHECK` no banco. O rótulo em português é papel do adapter web.
- `spring.jpa.hibernate.ddl-auto=validate` e `spring.jpa.open-in-view=false`: o Flyway é a fonte de verdade, como diz a regra 4 do modelo.

## 5. Roteiro em etapas

Cada etapa constrói de dentro para fora: domínio, aplicação, adapter de saída, adapter de entrada, bootstrap. Ao terminar, rode `./mvnw verify` e peça “revisa a etapa N”.

No domínio e na aplicação, o ciclo é teste primeiro: escreva um teste que falha para uma regra (`deveRecusarAdiamentoDepoisDaDataDoEvento_RN02`), faça passar com o mínimo de código, e só então melhore o desenho. O teste vira a primeira pessoa a usar a sua API, e isso mostra cedo quando um método está estranho. Nos adapters, escreva os testes junto com o código, sem a obrigação de vir antes.

### Etapa 0: preparação e documentos de base

**Conceito:** decidir antes de codar, e deixar a decisão escrita.

1. `git init`, um primeiro commit na `main` com o projeto gerado, o `CLAUDE.md` e o template de PR, e o repositório criado no GitHub. Nas configurações do repositório, proteja a `main`: merge só por PR. A partir daqui, cada etapa começa numa branch `etapa-<N>/<assunto>` e termina num PR, como descreve o `CLAUDE.md`.
2. Fixar a imagem do PostgreSQL (por exemplo `postgres:17`) no `compose.yaml` e no `TestcontainersConfiguration`, e trocar `mydatabase` por `bastidoor`.
3. Criar os documentos de base (lista completa na seção 6): `README.md`, `docs/arquitetura.md`, `docs/dominio.md` com o glossário e as regras da seção 3, os ADRs 0001 a 0004, e atualizar o `modelodedados.md` com a seção 4.

**Pronto quando:** um colega lê o README e o `arquitetura.md` e sabe onde colocar um novo caso de uso.

**Para pensar:** por que um ADR registra as alternativas descartadas, e não só a escolhida?

### Etapa 1: esqueleto multi-módulo

**Conceito:** a regra de dependência, garantida pelo compilador.

1. Transformar o `pom.xml` atual em pom pai (`<packaging>pom</packaging>`, `<modules>`, `dependencyManagement` herdado do Spring Boot).
2. Criar os cinco módulos com as dependências da seção 2. O `spring-boot-maven-plugin` só no bootstrap.
3. Mover `BastidoorApplication` e os testes atuais para o bootstrap. O `@SpringBootApplication` precisa escanear `com.znsk.bastidoor` para achar os adapters.
4. Segurança da fase 1 no adapter web: HTTP Basic com um usuário só, senha lida da variável de ambiente `BASTIDOOR_SENHA`, `/actuator/health` aberto. O núcleo nunca fica sabendo que existe login.

5. Integração contínua: `.github/workflows/ci.yml` roda `./mvnw verify` em todo PR, com Java 21. Os runners Ubuntu do GitHub já têm Docker, então o Testcontainers funciona lá. Depois do primeiro build verde, marque esse check como obrigatório na proteção da `main`.

**Pronto quando:** `./mvnw verify` passa localmente e no PR, a aplicação sobe com `docker compose`, e o experimento abaixo falha como esperado.

**Experimento:** importe `jakarta.persistence.Entity` numa classe do domain e compile. O erro é a arquitetura funcionando. Desfaça depois.

**Para pensar:** por que a configuração de segurança mora no adapter web, e não no bootstrap nem no núcleo?

### Etapa 2: fatia vertical com Pessoa

**Conceito:** o caminho completo de uma requisição, com pouca regra no meio. Porta de entrada, porta de saída, e os três modelos.

1. **Domínio:** `Pessoa`, `PessoaId`, `NomeArtistico` (obrigatório, sem espaço nas pontas), `Email`, `Links`, enum `Estilo`. Testes unitários puros.
2. **Aplicação:** `CadastrarPessoaUseCase` com `CadastrarPessoaCommand`, `BuscarPessoasQuery` (por trecho do nome, para o autocomplete de menções), porta `PessoaRepository` e os serviços. Teste com `PessoaRepositoryEmMemoria`.
3. **Persistência:** `V1__pessoa.sql`, `PessoaJpaEntity`, um repositório Spring Data, `PessoaPersistenceAdapter implements PessoaRepository` e o mapper entre entidade e domínio. Índice GIN em `estilos`.
4. **Web:** `PessoaController` com `POST /api/pessoas`, `GET /api/pessoas?busca=` e `GET /api/pessoas/{id}`; DTOs de entrada e saída; um `@RestControllerAdvice` que transforma exceção de domínio em Problem Details (RFC 9457). Teste com `@WebMvcTest` e o caso de uso mockado.
5. **Bootstrap:** `CasosDeUsoConfig` com um `@Bean` por serviço. Um teste ponta a ponta com Testcontainers.

**Teste de contrato:** escreva uma classe abstrata `PessoaRepositoryContrato` com os testes da porta e rode a mesma bateria contra o fake em memória e contra o adapter JPA. Para compartilhar, publique os testes da aplicação como `test-jar`. Assim o fake não mente.

**Pronto quando:** dá para cadastrar e buscar pessoas pela API, e o domínio não tem nenhum `import` de fora do JDK.

**Para pensar:** se amanhã o cadastro vier de uma planilha do Google em vez do Postgres, quais módulos você mexe? E se vier uma tela de linha de comando?

### Etapa 3: Membro

**Conceito:** regra que o agregado sozinho não garante.

1. `Membro` referencia a pessoa só pelo `PessoaId`: agregados se ligam por identidade, nunca por objeto.
2. `TornarMembroUseCase` verifica a RN-09 pela porta (`MembroRepository.existeParaPessoa`). A constraint `UNIQUE` em `membro.pessoa_id` fica como rede de segurança, e o adapter traduz a violação numa exceção do núcleo.
3. `AlterarStatusMembroUseCase` e `ListarMembrosQuery`.
4. Migração `V2__membro.sql`.

**Pronto quando:** tentar tornar membro uma pessoa que já é devolve 409 com uma mensagem clara.

**Para pensar:** por que a verificação está no serviço e também no banco? O que acontece com duas requisições ao mesmo tempo?

### Etapa 4: Local e Evento

**Conceito:** value objects, estados e o que se calcula em vez de guardar.

1. **Value objects:** `Capacidade` (positiva), `Dinheiro` (BigDecimal, nunca negativo), `Horario` com início e término. Um término antes do início quer dizer que a festa virou a meia-noite, e isso vale um teste.
2. **Evento:** referencia `LocalId` e `MembroId`. `criadoEm` vem do `Clock` e marca o início da sprint (RN-11). Transições de status como métodos (`avancarStatus()`, `voltarStatus()`, `cancelar()`), seguindo a RN-15. Evento com data no passado nasce Realizado ou Cancelado (RN-16). `ocupacao(Capacidade)` calculada (RN-13).
3. **Casos de uso:** `CadastrarLocalUseCase`, `CriarEventoUseCase` (confere pela `MembroRepository` que o responsável está Ativo, RN-10), `AvancarStatusEventoUseCase`, `VoltarStatusEventoUseCase`, `ListarEventosQuery`. O `RemarcarEventoUseCase` fica para a etapa 5, porque depende de tarefa.
4. **Porta `Transacao`:** `<T> T executar(Supplier<T> trabalho)`, implementada no adapter de persistência com `TransactionTemplate`. O fake só executa o `Supplier`. Registre a escolha no ADR 0004.
5. Migração `V3__local_e_evento.sql`.

**Pronto quando:** um evento criado aparece na listagem com ocupação calculada, e uma transição de status inválida é recusada pelo domínio.

**Para pensar:** o domínio poderia simplesmente chamar `LocalDate.now()`? O que se perde nos testes?

### Etapa 5: Tarefa, o coração

**Conceito:** agregado rico, com entidade interna, comandos e regra que cruza agregados.

1. **Domínio:** `Tarefa` é a raiz e contém a lista de `AlteracaoDePrazo`. Comportamento em métodos, sem setters: `criar(...)`, `iniciar()`, `concluir(hoje)`, `reabrir()`, `adiar(novoPrazo, motivo, agora, limite)`, `remover(agora)`, `situacaoDoPrazo(hoje)`. Cobre da RN-01 à RN-07.
2. **Menções:** value object `TextoComMencoes`, que extrai os `PessoaId` dos tokens (RN-08). O serviço confere que todas as pessoas existem pela `PessoaRepository`.
3. **Casos de uso:** `CriarTarefa` (responsável Ativo, RN-10, e evento não Realizado nem Cancelado, RN-16), `ReatribuirTarefa`, `EditarTarefa`, `IniciarTarefa`, `ConcluirTarefa`, `ReabrirTarefa`, `AdiarTarefa`, `RemoverTarefa`, `ListarTarefasQuery` (exige um período ou um evento, e aceita filtros de responsável, status e menção, sem paginação) e `ConsultarHistoricoDePrazoQuery`.
4. **Regra entre agregados:** `RemarcarEventoUseCase` muda a data do evento e, se for antecipação, puxa as tarefas abertas (RN-12), tudo dentro da mesma `Transacao`.
5. **Persistência:** `V4__tarefa.sql` com `tarefa`, `tarefa_historico_prazo` e `tarefa_mencao`. O adapter salva o agregado inteiro: tarefa, histórico e menções.
6. **API orientada a casos de uso:** `POST /api/tarefas/{id}/adiamentos`, `POST /api/tarefas/{id}/conclusao`, `DELETE /api/tarefas/{id}`. A API espelha o que o usuário faz, não as colunas da tabela.

```mermaid
sequenceDiagram
    participant C as TarefaController
    participant S as AdiarTarefaService
    participant T as Transacao
    participant R as TarefaRepository
    participant E as EventoRepository
    participant D as Tarefa
    C->>S: adiar(AdiarTarefaCommand)
    S->>T: executar(...)
    T->>R: buscarPorId(id)
    T->>E: dataDoEvento(eventoId)
    T->>D: adiar(novoPrazo, motivo, agora, limite)
    D-->>T: ok ou PrazoInvalidoException
    T->>R: salvar(tarefa)
    S-->>C: TarefaAdiada
```

Esqueleto das assinaturas, para servir de referência ao padrão:

```java
// application/tarefa/port/in
public interface AdiarTarefaUseCase {
    TarefaAdiada adiar(AdiarTarefaCommand comando);
}

public record AdiarTarefaCommand(TarefaId tarefaId, LocalDate novoPrazo, String motivo) {
    public AdiarTarefaCommand {
        Objects.requireNonNull(tarefaId);
        Objects.requireNonNull(novoPrazo);
    }
}

// application/tarefa/port/out
public interface TarefaRepository {
    Optional<Tarefa> buscarPorId(TarefaId id);
    Tarefa salvar(Tarefa tarefa);
}
```

**Pronto quando:** cada RN de 01 a 08, a 10 e a 12 tem pelo menos um teste com o código dela no nome, e a cobertura do domínio de tarefa é perto de total.

**Para pensar:** a regra “prazo ≤ data do evento” mora na `Tarefa`, mas a data vem do `Evento`. Por que o serviço passa a data como argumento em vez de a tarefa carregar o evento?

### Etapa 6: Calendário, o lado de leitura

**Conceito:** consulta com porta própria e modelo de leitura (CQRS leve). Domínio contra apresentação.

1. **Porta de entrada:** `ConsultarCalendarioQuery.consultar(de, ate)` devolve um `CalendarioDoPeriodo`: para cada dia, os eventos e as entregas agrupadas por responsável, com o status resumido da RN-14.
2. **Porta de saída:** `CalendarioQuery`, implementada no adapter de persistência com uma consulta de projeção. Ela não carrega agregados: leitura não precisa passar pelas regras de escrita.
3. **Web:** `GET /api/calendario?de=2026-12-01&ate=2026-12-31`. As iniciais e a cor do ícone são calculadas aqui, porque são apresentação. Tarefas sem responsável aparecem num grupo próprio.

**Pronto quando:** a resposta do calendário de um mês sai de uma consulta só, e os testes cobrem dia sem nada, pessoa com várias tarefas de status diferentes e tarefa removida.

**Para pensar:** por que as iniciais não são um método de `Pessoa`? Em que caso passariam a ser?

### Etapa 7: Line-up e Lançamento, prova de fixação

**Conceito:** repetir o padrão sem roteiro detalhado. Esta etapa mede o que ficou.

- **Line-up:** combinação única de evento e pessoa, funil de status (Prospectado até Confirmado ou Recusado), ordem e horário do set, cachê combinado.
- **Lançamento:** receita ou despesa, valores sempre positivos (o tipo define o sinal), status, vencimento e pagamento.
- **Regra entre agregados:** `PagarCacheUseCase` cria um lançamento de despesa ligado ao line-up.
- **Leitura:** `ResumoFinanceiroDoEventoQuery` com previsto, realizado e diferença por categoria.

Antes de codar, escreva as regras novas em `docs/dominio.md` e um ADR se surgir alguma decisão.

### Etapa 8: endurecimento e fechamento

1. Opcional: ArchUnit no bootstrap para o que o compilador não vê, como “serviços só dependem de portas” e as convenções de nome.
2. Revisar todos os ADRs, completar `docs/api.md` e `docs/operacao.md`.
3. Rodar os testes de contrato de todas as portas.
4. Listar no `docs/roadmap.md` o que fica para a fase 2.

## 6. Documentos em `docs/`

| Documento | Conteúdo | Etapa |
| --- | --- | --- |
| `README.md` (raiz) | O que é o Bastidoor, como rodar em dois comandos, mapa dos documentos | 0, revisado na 8 |
| `docs/arquitetura.md` | Visão hexagonal, diagrama de contexto, módulos, regra de dependência, fluxo de uma requisição, onde colocar cada coisa | 0, cresce a cada etapa |
| `docs/adr/` | Um arquivo por decisão, no formato contexto, decisão, alternativas e consequências | 0 em diante |
| `docs/dominio.md` | Linguagem ubíqua (glossário), agregados, invariantes e regras numeradas | 0, cresce a cada etapa |
| `docs/modelodedados.md` | O que já existe, atualizado com a seção 4 deste plano | 0, e a cada migração |
| `docs/api.md` | Endpoints, exemplos de requisição e resposta, formato de erro (Problem Details) e códigos HTTP | 2 em diante |
| `docs/testes.md` | Estratégia: o que se testa em cada camada, com qual ferramenta, e testes de contrato | 2 |
| `docs/desenvolvimento.md` | Ambiente local, variáveis de ambiente, convenções de nome e pacote, checklist para criar um caso de uso, padrão de branches, commits e PRs com exemplos | 1 |
| `docs/operacao.md` | Configuração, health check, backup do banco, troca da senha do coletivo | 8 |
| `docs/roadmap.md` | Fase 1 e fase 2, incluindo os pontos em aberto que hoje estão no modelo de dados | 0 |
| `docs/plano-de-implementacao.md` | Este documento | feito |

ADRs previstos:

| ADR | Decisão |
| --- | --- |
| 0001 | Arquitetura hexagonal |
| 0002 | Multi-módulo Maven para garantir as fronteiras |
| 0003 | Domínio e aplicação sem frameworks e sem Lombok |
| 0004 | Transação como porta de saída |
| 0005 | Ids `bigint` gerados pelo banco |
| 0006 | Calendário como consulta com modelo de leitura próprio |
| 0007 | Menções como token no texto, com tabela derivada |
| 0008 | Histórico de prazo e remoção lógica |
| 0009 | Acesso da fase 1 por senha única |
| 0010 | API REST antes do front |

## 7. Estratégia de testes

| Camada | O que se testa | Como | Spring? | Banco? |
| --- | --- | --- | --- | --- |
| Domínio | Regras e invariantes (RN-xx) | JUnit e AssertJ | Não | Não |
| Aplicação | Orquestração dos casos de uso | Fakes em memória das portas de saída | Não | Não |
| Persistência | Mapeamento, consultas, migrações | `@DataJpaTest` com Testcontainers, e o teste de contrato da porta | Parcial | Sim |
| Web | Rotas, validação, JSON, erros, segurança | `@WebMvcTest` com a porta de entrada mockada | Parcial | Não |
| Ponta a ponta | A aplicação inteira montada | `@SpringBootTest` com Testcontainers, poucos casos felizes | Sim | Sim |

A pirâmide fica larga embaixo: a maior parte dos testes não sobe Spring nem banco e roda em milissegundos. É um dos ganhos mais concretos do padrão.

## 8. Checklist de um caso de uso

Use para cada caso de uso novo, e é o que a revisão confere:

- [ ] A regra está em `docs/dominio.md` com código RN.
- [ ] O teste da regra foi escrito antes do código, no domínio e no serviço.
- [ ] O comportamento está no domínio, em método com nome do negócio. Sem setter público.
- [ ] Porta de entrada e comando (`record`) no módulo de aplicação.
- [ ] O serviço depende só de portas e do `Clock`.
- [ ] Teste do serviço com fakes, sem Spring.
- [ ] O adapter de saída mapeia entidade e domínio. Nenhuma entidade JPA sai do módulo.
- [ ] O controller converte DTO em comando e resultado em DTO. Não serializa o domínio direto.
- [ ] As exceções de domínio viram Problem Details com o código HTTP certo (400 entrada malformada, 404 não encontrado, 409 conflito, 422 regra violada).
- [ ] Migração Flyway nova, se houver mudança de banco. Nunca editar uma migração já aplicada.
- [ ] `docs/api.md` atualizado.

## 9. Armadilhas comuns

| Armadilha | Sintoma | Correção |
| --- | --- | --- |
| Domínio anêmico | `tarefa.setPrazo(...)` no serviço | `tarefa.adiar(...)`, com a regra dentro |
| Porta com cara de framework | `Page<Tarefa>` ou `Pageable` na porta de saída | Tipos próprios, como `Pagina<T>` e `Paginacao` |
| Entidade JPA vazando | Controller recebe `TarefaJpaEntity` | O módulo web nem enxerga a entidade. Se compila, a estrutura está errada |
| Validação num lugar só | Bean Validation fazendo papel de regra de negócio | Formato no DTO (`@NotBlank`). Regra no domínio |
| Adapter decidindo regra | `if` de negócio no `PersistenceAdapter` | O adapter traduz e salva. Quem decide é o domínio |
| Um serviço por agregado | `TarefaService` com 15 métodos | Um serviço por caso de uso. Mais arquivos, cada um com um motivo para mudar |
| Mock em todo teste | Teste do serviço quebra a cada refatoração | Fakes em memória, validados pelo teste de contrato |

## 10. Pontos em aberto

Nenhum por enquanto. Decisões fechadas durante o planejamento:

- [x] Listagem de tarefas sem paginação na fase 1: período ou evento obrigatório, mais filtros. Se o volume crescer, a paginação entra como parâmetro opcional, com tipos próprios na porta (`Paginacao` e `Pagina<T>`), nunca os do Spring Data.
