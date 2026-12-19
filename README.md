# Bastidoor

O Bastidoor resolve a comunicação entre pessoas de áreas diferentes de um mesmo coletivo. O calendário é a visão principal: nele aparece a agenda de todos, com o ícone de cada responsável no dia das suas entregas e o status de cada tarefa. A plataforma também centraliza os contatos do coletivo, que podem ser mencionados no texto das tarefas.

A fase 1 atende um coletivo só e entrega uma API REST. O front do calendário vem depois, como mais um adapter.

## Stack

Java 21, Spring Boot 4.2 (Web MVC, Validation, Security, Data JPA, Actuator), PostgreSQL 17, Flyway, Testcontainers e Docker Compose. Arquitetura hexagonal (ports and adapters) com Maven multi-módulo.

## Como rodar

Pré-requisitos: JDK 21 e Docker em execução.

```bash
./mvnw verify            # compila e roda todos os testes, sobe o PostgreSQL com Testcontainers
./mvnw spring-boot:run   # sobe a aplicação; o PostgreSQL do compose.yaml sobe junto
```

No Windows, use `.\mvnw.cmd`. A partir da etapa 1 do plano, a aplicação passa a ser iniciada pelo módulo `bastidoor-bootstrap` e exige a variável de ambiente `BASTIDOOR_SENHA`. Os detalhes vão para `docs/desenvolvimento.md`.

## Documentação

| Documento | Para que serve |
| --- | --- |
| [Plano de implementação](docs/plano-de-implementacao.md) | O roteiro da fase 1, etapa por etapa |
| [Arquitetura](docs/arquitetura.md) | Como o hexágono está montado e onde colocar cada coisa |
| [Domínio](docs/dominio.md) | Glossário, agregados e regras de negócio (RN-xx) |
| [Modelo de dados](docs/modelodedados.md) | Tabelas, colunas e relacionamentos |
| [Decisões de arquitetura](docs/adr/README.md) | Os ADRs, com o porquê de cada escolha |
| [Roadmap](docs/roadmap.md) | O que entra na fase 1 e o que fica para a fase 2 |

## Como contribuir

Cada etapa do plano é feita numa branch `etapa-<N>/<assunto>` e entra na `main` por pull request. As convenções de branch, commit e PR estão no [CLAUDE.md](CLAUDE.md) e, com exemplos, em `docs/desenvolvimento.md`.
