# 0003. Domínio e aplicação sem frameworks e sem Lombok

- **Status:** Substituído por [0012](0012-spring-no-nucleo-por-anotacoes.md)
- **Data:** 2026-12-19

## Contexto

- O JPA exige construtor vazio e empurra para setters públicos. Com isso, qualquer código consegue mudar o prazo de uma tarefa sem passar pela regra de adiamento (RN-03).
- O Lombok gera setters, `equals` e `toString` com facilidade, e é fácil furar uma invariante sem perceber.
- O Java 21 tem `record`, que já resolve value objects e comandos sem gerar código.

## Decisão

Os módulos `domain` e `application` usam só o JDK: sem Spring, Jakarta, JPA, Jackson nem Lombok. Value objects e comandos são `record`, e o comportamento fica em métodos com nome do negócio, como `tarefa.adiar(...)`. O Lombok fica liberado nos adapters e no bootstrap.

## Alternativas consideradas

- **A entidade JPA como domínio:** menos código e nenhum mapper, mas o modelo de negócio fica moldado pelo banco.
- **Domínio com anotações JPA:** evita o mapper, mas mantém o construtor vazio e a dependência do Jakarta no núcleo.
- **Lombok no domínio, só com `@Value` e `@Builder`:** menos código repetido, mas os `record` já cobrem isso, e o caminho até um `@Data` é curto.

## Consequências

**Positivas**

- Só se muda uma tarefa pelos métodos que aplicam as regras.
- Os testes do núcleo rodam sem Spring e sem banco.

**Negativas**

- Cada adapter precisa de um mapper entre o seu modelo e o domínio.
- O `equals` e o `hashCode` das entidades são escritos à mão.
- Mais código do que com Lombok.
