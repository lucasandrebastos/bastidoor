# 0012. Spring no núcleo só por anotações

- **Status:** Aceito
- **Data:** 2026-12-19
- **Substitui:** ADR 0003

## Contexto

- O ADR 0003 deixou o núcleo só com o JDK. Para isso, o bootstrap registrava cada serviço como bean, um por um.
- O buckpal, referência do projeto (ADR 0011), faz diferente: o pacote `common` tem as anotações `@UseCase`, `@WebAdapter` e `@PersistenceAdapter`, que são `@Component` do Spring com nome de papel.
- O que o ADR 0003 protegia de verdade era o modelo de domínio: sem JPA moldando a entidade e sem setters furando as regras.

## Decisão

O núcleo pode depender do Spring só por anotações: os estereótipos de `common` nos serviços e `@Transactional` (ADR 0013). O modelo de domínio (`application.domain.model`) continua sem JPA, sem Jackson, sem anotações do Spring e sem setters públicos.

## Alternativas consideradas

- **Manter o ADR 0003:** núcleo puro, mas com o registro manual de cada serviço e longe da referência.
- **Spring livre no núcleo:** menos regra para lembrar, mas abre caminho para o modelo virar entidade JPA.

## Consequências

**Positivas**

- Um serviço novo vira bean só com `@UseCase`, e a anotação diz qual o papel dele.
- O modelo continua protegido, e o ArchUnit confere isso.

**Negativas**

- Os serviços dependem do Spring. Ainda dá para testá-los sem Spring, criando o serviço com os fakes no construtor, mas a disciplina passa a ser do teste.
- A fronteira fica mais sutil: Spring é permitido no serviço e proibido no modelo, que estão no mesmo pacote `application.domain`.
