# 0011. Módulo único com ArchUnit

- **Status:** Aceito
- **Data:** 2026-12-19
- **Substitui:** ADR 0002

## Contexto

- O ADR 0002 dividiu o projeto em cinco módulos Maven para o compilador barrar dependências erradas.
- Na prática, os cinco poms trouxeram mais estrutura do que o projeto pede agora, e o formato se afasta da referência que o projeto escolheu seguir: o [buckpal](https://github.com/thombergs/buckpal), do livro *Get Your Hands Dirty on Clean Architecture*.
- O buckpal usa um módulo só, com os pacotes `adapter`, `application` e `common`.

## Decisão

Um módulo Maven só, com a estrutura de pacotes do buckpal: `adapter.in.web`, `adapter.out.persistence`, `application.domain.model`, `application.domain.service`, `application.port.in`, `application.port.out` e `common`. As fronteiras do hexágono passam a ser conferidas por testes ArchUnit, que rodam em todo `./mvnw verify`.

## Alternativas consideradas

- **Manter os cinco módulos (ADR 0002):** garantia pelo compilador, mas com a estrutura mais pesada e longe da referência escolhida.
- **Três módulos (núcleo, infraestrutura e bootstrap):** protege o núcleo pelo compilador, mas é um formato só nosso, sem referência para comparar.
- **Módulo único sem ArchUnit:** o mais simples, mas a regra de dependência vira só convenção.

## Consequências

**Positivas**

- Um pom só, um build mais simples e a mesma estrutura do livro.
- Mover uma classe de pacote é trivial.

**Negativas**

- Uma dependência errada compila. O erro só aparece quando os testes rodam, no `./mvnw verify` ou no CI.
- As regras do ArchUnit precisam ser mantidas: uma regra que falta é uma fronteira sem guarda.
