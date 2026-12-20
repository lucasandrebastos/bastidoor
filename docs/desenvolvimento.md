# Desenvolvimento

Como preparar o ambiente, rodar o projeto e contribuir. As regras curtas estão no [CLAUDE.md](../CLAUDE.md), e este documento traz os detalhes e exemplos.

## Ambiente

- JDK 21
- Docker em execução: o `compose.yaml` sobe o PostgreSQL para rodar a aplicação, e o Testcontainers sobe outro para os testes
- Não precisa instalar o Maven: use o `./mvnw` (ou `.\mvnw.cmd` no PowerShell)

## Variáveis de ambiente

| Variável | Para quê | Obrigatória |
| --- | --- | --- |
| `BASTIDOOR_SENHA` | Senha do usuário `coletivo` (ADR 0009). Sem ela, a aplicação não sobe | Sim, para rodar. Os testes usam uma senha própria |

Para definir na sessão do terminal:

```powershell
$env:BASTIDOOR_SENHA = "uma-senha-local"
```

```bash
export BASTIDOOR_SENHA=uma-senha-local
```

## Comandos

| Comando | O que faz |
| --- | --- |
| `./mvnw verify` | Compila e roda todos os testes, inclusive os de arquitetura |
| `./mvnw test -Dtest=ArquiteturaTest` | Roda só as regras de arquitetura |
| `./mvnw spring-boot:run` | Sobe a aplicação na porta 8080, com o PostgreSQL do `compose.yaml` |

Com a aplicação no ar:

```bash
curl localhost:8080/actuator/health          # aberto, sem senha
curl -u coletivo:$BASTIDOOR_SENHA localhost:8080/api/...
```

## Banco de desenvolvimento

O `./mvnw spring-boot:run` sobe o PostgreSQL do `compose.yaml` sozinho e para junto com a aplicação. Para olhar as tabelas num cliente como DBeaver ou pgAdmin:

| Campo | Valor |
| --- | --- |
| Host e porta | `localhost:5432` |
| Banco | `bastidoor` |
| Usuário e senha | `bastidoor` / `secret` (só para o ambiente local) |

Os dados ficam no volume `bastidoor-dados`, que o Docker lista como `bastidoor_bastidoor-dados` (o Compose põe o nome do projeto na frente), e sobrevivem a um `docker compose down`. Para começar do zero, apague o volume com `docker compose down -v`. Na próxima subida, o Flyway recria o esquema.

A porta 5432 precisa estar livre: se outro PostgreSQL estiver rodando na máquina, pare-o antes.

## Pacotes

O desenho está em [arquitetura.md](arquitetura.md). Em resumo, com um subpacote por assunto em cada um:

| Pacote | O que vai nele |
| --- | --- |
| `application.domain.model.<assunto>` | Entidades e value objects com as regras |
| `application.domain.service.<assunto>` | Serviços `@UseCase`, um por caso de uso |
| `application.port.in.<assunto>` | Interfaces dos casos de uso e comandos |
| `application.port.out.<assunto>` | Portas de saída |
| `adapter.in.web.<assunto>` | Controllers `@WebAdapter` e DTOs |
| `adapter.out.persistence.<assunto>` | Entidades JPA e adapters `@PersistenceAdapter` |
| `common` | Os estereótipos |

Se uma dependência quebrar a direção do hexágono, o `ArquiteturaTest` falha e diz qual regra e qual classe. Uma dependência nova no pom precisa de justificativa no PR, e de um ADR se mudar o desenho.

## Criando um caso de uso

Siga o checklist da seção 8 do [plano](plano-de-implementacao.md). Na ordem:

1. A regra em `docs/dominio.md`, com código RN.
2. O teste do domínio, falhando. Depois o código do domínio.
3. A porta de entrada, o comando e o teste do serviço com fakes, falhando. Depois o serviço.
4. A porta de saída, o adapter e o teste de contrato.
5. O controller, os DTOs e o `@WebMvcTest`.
6. As anotações `@UseCase`, `@WebAdapter` e `@PersistenceAdapter`, e o `ArquiteturaTest` passando.
7. `docs/api.md` atualizado.

## Branches, commits e PRs

### Branches

Uma por etapa do plano, criada a partir da `main` atualizada:

```bash
git switch main && git pull
git switch -c etapa-2/pessoa
```

Fora das etapas: `fix/<assunto>` para correções e `docs/<assunto>` para documentação solta.

### Commits

[Conventional Commits](https://www.conventionalcommits.org/pt-br/), com a descrição em português, no imperativo e em minúsculas:

```
<tipo>(<escopo>): <descrição>
```

| Tipo | Quando | Exemplo |
| --- | --- | --- |
| `feat` | Comportamento novo | `feat(tarefa): adiar tarefa registrando histórico de prazo` |
| `test` | Só testes, como o teste que falha antes do código | `test(tarefa): RN-02 recusa prazo depois do evento` |
| `fix` | Correção de bug | `fix(web): devolver 422 quando o prazo passa do evento` |
| `refactor` | Muda o código sem mudar o comportamento | `refactor(persistence): extrair mapper de tarefa` |
| `docs` | Só documentação | `docs(adr): 0005 ids bigint gerados pelo banco` |
| `build` | Maven, Docker, dependências | `build: atualizar o ArchUnit` |
| `chore` | Manutenção que não entra nos outros | `chore: ignorar arquivos da IDE` |

O escopo é o assunto (`tarefa`, `evento`) ou a camada (`web`, `persistence`). Um commit tem um tipo só: se a mudança tem dois tipos, são dois commits.

### Pull requests

- Toda etapa termina num PR da branch dela para a `main`. O título segue o padrão de commit, como `feat: etapa 2, pessoa`.
- A descrição segue o [template](../.github/pull_request_template.md): o que entrou, as regras cobertas, o checklist, a resposta ao "Para pensar" da etapa e as dúvidas.
- O merge só acontece com o CI verde e a revisão feita. A `main` é protegida por uma ruleset: não aceita push direto, force push nem deleção.
