# 0013. `@Transactional` nos serviços

- **Status:** Aceito
- **Data:** 2026-12-19
- **Substitui:** ADR 0004

## Contexto

- O ADR 0004 criou a porta `Transacao` porque o núcleo não enxergava o Spring.
- Com o ADR 0012, os serviços podem usar anotações do Spring, e esse motivo deixou de existir.
- Remarcar um evento continua mexendo no evento e em várias tarefas (RN-12), e precisa ser atômico.

## Decisão

Os serviços que escrevem levam `@Transactional`, como no buckpal. A porta `Transacao` não será criada.

## Alternativas consideradas

- **Manter a porta `Transacao` (ADR 0004):** a transação fica explícita no código, mas é uma peça a mais que o resto do núcleo já não exige.
- **`@Transactional` nos adapters de persistência:** não cobre o caso de uso que salva dois agregados.

## Consequências

**Positivas**

- Menos código: a transação é uma anotação.
- É o padrão que a maioria dos projetos Spring usa.

**Negativas**

- A transação some do corpo do método. Quem lê precisa olhar a anotação.
- Nos testes sem Spring, a anotação não faz nada. A atomicidade só é testada com o Spring no ar.
