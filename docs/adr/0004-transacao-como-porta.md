# 0004. Transação como porta de saída

- **Status:** Substituído por [0013](0013-transactional-nos-servicos.md)
- **Data:** 2026-12-19

## Contexto

- Alguns casos de uso mudam mais de um agregado. Remarcar um evento altera o evento e puxa várias tarefas (RN-12), e tudo precisa dar certo ou nada.
- O módulo de aplicação não enxerga o Spring (ADR 0003), então `@Transactional` nem compila lá.

## Decisão

Criar a porta de saída `Transacao`, com `<T> T executar(Supplier<T> trabalho)`. O adapter de persistência a implementa com `TransactionTemplate`, e o serviço envolve o seu trabalho nela de forma explícita.

## Alternativas consideradas

- **Liberar o `spring-tx` só para usar `@Transactional` na aplicação:** simples e conhecido, mas abre uma exceção ao ADR 0003.
- **`@Transactional` nos métodos do adapter de persistência:** cada `salvar` ganha a sua transação, mas um caso de uso que salva o evento e as tarefas fica sem atomicidade.
- **Proxy transacional no bootstrap, envolvendo cada caso de uso:** o serviço fica limpo, mas a transação vira mágica escondida na configuração.

## Consequências

**Positivas**

- A transação aparece no código do serviço: quem lê sabe o que é atômico.
- O fake em memória é trivial: só executa o trabalho.

**Negativas**

- O serviço precisa lembrar de usar a porta. Esquecer não dá erro de compilação, e só um teste de integração pega.
- Uma linha a mais em cada caso de uso que escreve.
