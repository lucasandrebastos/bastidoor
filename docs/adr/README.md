# Decisões de arquitetura (ADRs)

Um ADR registra uma decisão que muda o desenho do sistema: o contexto, o que foi decidido, as alternativas descartadas e as consequências. Ele serve para quem chega depois entender o porquê, e para quem decidiu não ter de lembrar.

## Como escrever

- Copie o [template](template.md) para `NNNN-titulo-em-kebab-case.md`, com o próximo número livre.
- Um ADR por decisão. Se a decisão tem duas partes independentes, são dois ADRs.
- Escreva as alternativas descartadas com o mesmo cuidado da escolhida. É a parte que mais ajuda quem lê depois.
- Um ADR aceito não é reescrito. Se a decisão mudar, um ADR novo substitui o antigo, e o antigo ganha o status “Substituído por NNNN”.

Status possíveis: Proposto, Aceito, Rejeitado, Substituído por NNNN.

## Índice

| ADR | Decisão | Status | Etapa |
| --- | --- | --- | --- |
| [0001](0001-arquitetura-hexagonal.md) | Arquitetura hexagonal | Aceito | 0 |
| [0002](0002-multi-modulo-maven.md) | Multi-módulo Maven para garantir as fronteiras | Aceito | 0 |
| [0003](0003-nucleo-sem-frameworks.md) | Domínio e aplicação sem frameworks e sem Lombok | Aceito | 0 |
| [0004](0004-transacao-como-porta.md) | Transação como porta de saída | Aceito | 0 |
| 0005 | Ids `bigint` gerados pelo banco | A escrever | 2 |
| 0006 | Calendário como consulta com modelo de leitura próprio | A escrever | 6 |
| 0007 | Menções como token no texto, com tabela derivada | A escrever | 5 |
| 0008 | Histórico de prazo e remoção lógica | A escrever | 5 |
| 0009 | Acesso da fase 1 por senha única | A escrever | 1 |
| 0010 | API REST antes do front | A escrever | 1 |
