# Bastidoor

API REST que centraliza tarefas, eventos e contatos de um coletivo, com o calendário como visão principal. Java 21, Spring Boot 4.2, PostgreSQL e Flyway, em arquitetura hexagonal (ports and adapters), num módulo Maven só, com a estrutura de pacotes do [buckpal](https://github.com/thombergs/buckpal).

O roteiro está em `docs/plano-de-implementacao.md`. As regras de negócio estão em `docs/dominio.md` (códigos RN-xx), as decisões em `docs/adr/` e o modelo de dados em `docs/modelodedados.md`. Leia o que for relevante antes de sugerir qualquer mudança.

## Modo de trabalho

Este projeto é um exercício para aprender arquitetura hexagonal. O desenvolvedor escreve o código, e o Claude guia e revisa.

- Não escreva código de produção em `application` (modelo, serviços e portas), a não ser que o pedido seja explícito. Explique o conceito, mostre assinaturas e aponte o caminho.
- Em `adapter`, `common`, configuração e documentação, pode escrever quando pedirem.
- Quando um pedido violar uma regra abaixo, diga qual regra e por quê antes de qualquer coisa. Não contorne em silêncio.
- Prefira fazer uma pergunta que leve à resposta a entregar a correção pronta, sobretudo em dúvidas de desenho.

## Status da etapa

Toda resposta termina com o status da etapa atual do plano, neste formato:

```
Etapa N, <assunto>: X% concluída, falta Y%
Falta:
- <item pendente>
- <item pendente>
```

- A etapa atual é a de menor número que ainda não teve o PR mergeado na `main`. Confira pela branch atual, pelo `git log` e pelo `docs/roadmap.md`.
- Os itens da etapa são os passos numerados dela no plano, os documentos que a seção 6 do plano marca para ela, o `./mvnw verify` passando e o PR mergeado na `main`. Este último é sempre o último item.
- O percentual é a quantidade de itens feitos dividida pelo total, arredondada para o inteiro mais próximo. Conte como feito só o que foi conferido no repositório. O que não dá para conferir daqui, como a proteção da `main` no GitHub, conta como pendente com a observação "a confirmar".
- Quando uma etapa fecha, atualize a situação dela em `docs/roadmap.md` no mesmo PR.

## Revisão

Quando pedirem "revisa a etapa N" ou uma revisão de código:

1. Confira a seção da etapa no plano, o checklist de caso de uso (seção 8) e as armadilhas (seção 9).
2. Rode `./mvnw verify` e informe o resultado real.
3. Liste os achados do mais grave ao menos grave, cada um com `arquivo:linha`, a regra ou o conceito violado e uma pergunta ou sugestão.
4. Separe o que quebra a arquitetura do que é estilo.
5. Termine dizendo se a etapa está pronta, com base no critério "Pronto quando" do plano.

## Regras de arquitetura

Um módulo só, com os pacotes do buckpal (ADR 0011). Dependências só apontam para dentro: `adapter` → `application.port` → `application.domain`. O `ArquiteturaTest` (ArchUnit) confere estas regras em todo `./mvnw verify`.

```
com.znsk.bastidoor
├── adapter/in/web            controllers, DTOs, erros, segurança
├── adapter/out/persistence   entidades JPA, repositórios, @PersistenceAdapter
├── application/domain/model  entidades e value objects com as regras
├── application/domain/service  serviços @UseCase, um por caso de uso
├── application/port/in       interfaces dos casos de uso e comandos
├── application/port/out      o que o núcleo precisa de fora
├── common                    @UseCase, @WebAdapter, @PersistenceAdapter
└── BastidoorApplication
```

- `application` nunca depende de `adapter`. `adapter.in` e `adapter.out` não se conhecem.
- `application.domain.model` não usa JPA, Jackson nem anotação do Spring, não tem setters públicos e não depende de serviços nem de portas (ADR 0012).
- Os serviços usam do Spring só anotações: `@UseCase` e, quando escrevem, `@Transactional` (ADR 0012 e ADR 0013). Nada de `@Autowired`: dependências pelo construtor.
- `java.time.Clock` é a única fonte de data e hora do núcleo. Nunca `LocalDate.now()` sem `Clock`.
- Portas de saída usam tipos próprios. Nada de `Page`, `Pageable`, `Optional` de entidade JPA ou tipo do Spring Data.
- Agregados se referenciam por id (`PessoaId`, `EventoId`), nunca por objeto.
- Entidades JPA nunca saem de `adapter.out.persistence`. Controllers não serializam objetos de domínio: convertem DTO em comando e resultado em DTO.
- Uma regra de arquitetura nova vira uma regra no `ArquiteturaTest`. Uma dependência nova no pom exige justificativa, e um ADR se mudar o desenho.

## Design

- Domínio rico: o comportamento fica em métodos com nome do negócio (`tarefa.adiar(...)`). Sem setters públicos.
- Value objects e comandos são `record` e validam no construtor.
- Um serviço por caso de uso (`AdiarTarefaService implements AdiarTarefaUseCase`), não um serviço por agregado.
- Regra de negócio mora no domínio. O serviço orquestra: carrega pelas portas, chama o domínio e salva. O adapter só traduz.
- Formato de entrada é validado no DTO com Bean Validation. Invariante é validada no domínio.
- Exceções de domínio viram Problem Details (RFC 9457) no `@RestControllerAdvice`: 400 entrada malformada, 404 não encontrado, 409 conflito, 422 regra violada.
- Sem Lombok (ADR 0014). Value objects, comandos e DTOs são `record`. O resto é escrito à mão.

## Nomes

Os conceitos do negócio ficam em português, na linguagem do `docs/dominio.md`. Os sufixos técnicos ficam em inglês.

- `<Verbo><Coisa>UseCase`, `<Verbo><Coisa>Command`, `<Verbo><Coisa>Service`
- `<Consultar|Listar><Coisa>Query` para portas de leitura
- `<Coisa>Repository` para portas de persistência, `<Coisa>PersistenceAdapter` para a implementação
- `<Coisa>JpaEntity`, `<Coisa>Request`, `<Coisa>Response`, `<Porta>EmMemoria` para fakes de teste
- Pacotes: o pacote do buckpal mais um subpacote por assunto, como `application.port.in.tarefa`, `application.domain.model.tarefa` e `adapter.out.persistence.tarefa`

## Testes

- No domínio e na aplicação, o teste vem antes do código. Nos adapters, vem junto.
- O nome do teste cita a regra quando houver uma: `deveRecusarAdiamentoDepoisDaDataDoEvento_RN02`.
- Testes de serviço criam o serviço com `new`, passando fakes em memória no construtor: sem Spring e sem Mockito. Cada fake passa pelo mesmo teste de contrato que o adapter real.
- Testes de persistência usam Testcontainers com PostgreSQL, nunca H2.
- `@WebMvcTest` mocka a porta de entrada. Os testes ponta a ponta usam `@SpringBootTest` e cobrem poucos casos felizes.
- Não declare uma etapa pronta sem rodar `./mvnw verify`.

## Banco de dados

- O Flyway é a fonte de verdade, e o Hibernate só valida (`ddl-auto=validate`).
- Nunca edite uma migração já aplicada. Mudança vira uma migração nova.
- Status e enums são gravados como código (`A_FAZER`) com `CHECK` no banco.
- Toda mudança de esquema atualiza `docs/modelodedados.md`.

## Comandos

```bash
./mvnw verify                          # compila e roda todos os testes, inclusive os de arquitetura
./mvnw test -Dtest=ArquiteturaTest     # só as regras de arquitetura
./mvnw spring-boot:run                 # sobe a aplicação com o docker compose
```

No PowerShell, use `.\mvnw.cmd` no lugar de `./mvnw`. A senha do coletivo vem da variável de ambiente `BASTIDOOR_SENHA` e nunca entra no código.

## Git e pull requests

O repositório fica no GitHub. A versão detalhada, com exemplos, está em `docs/desenvolvimento.md`.

- `main` sempre compila e passa no `./mvnw verify`. Só recebe merge de PR, nunca commit direto.
- Branches: uma por etapa, `etapa-<N>/<assunto>` (`etapa-5/tarefa`). Fora das etapas: `fix/<assunto>` e `docs/<assunto>`.
- Commits em Conventional Commits, com a descrição em português: `<tipo>(<escopo>): <descrição>`. Tipos: `feat`, `fix`, `test`, `refactor`, `docs`, `build`, `chore`. Escopo: o assunto (`tarefa`, `evento`) ou a camada (`web`, `persistence`).
- No ciclo de teste primeiro, o teste que falha pode ter commit próprio antes da implementação: `test(tarefa): RN-02 recusa prazo depois do evento`.
- Toda etapa termina em um PR da branch dela para a `main`, e a etapa só conta como concluída depois do merge. O título segue o padrão de commit, e a descrição segue `.github/pull_request_template.md`.
- Merge só com `./mvnw verify` passando e a revisão feita.
- O Claude só faz commit, push ou PR quando pedirem, nunca commita na `main` e nunca usa `--no-verify`.

## Documentação

A tarefa só termina com a documentação em dia:

- Regra nova ou alterada: `docs/dominio.md`
- Endpoint novo ou alterado: `docs/api.md`
- Decisão de desenho: um ADR novo em `docs/adr/`
