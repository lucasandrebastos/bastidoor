# 0014. Sem Lombok

- **Status:** Aceito
- **Data:** 2026-12-20

## Contexto

- O projeto veio do Spring Initializr com o Lombok, e nenhuma classe chegou a usá-lo.
- O Java 21 tem `record`, que já resolve value objects, comandos e DTOs sem gerar código.
- O Lombok gera setters, `equals` e construtores sem que apareçam no código. Num projeto de estudo, o que fica escondido não é aprendido, e um `@Data` no modelo fura as regras sem ninguém ver.

## Decisão

O projeto não usa Lombok. A dependência e o processador de anotações saem do `pom.xml`. Value objects, comandos e DTOs são `record`. Entidades do modelo e entidades JPA têm construtores, getters, `equals` e `hashCode` escritos à mão, só os que forem necessários.

## Alternativas consideradas

- **Lombok liberado, menos `@Data` e `@Setter` no modelo:** menos código repetido, mas a regra depende de alguém lembrar dela, e o ArchUnit não enxerga anotações do Lombok, que somem na compilação.
- **Lombok só nos adapters:** cobre a parte mais repetitiva, as entidades JPA, mas mantém duas formas de escrever classe no mesmo projeto.

## Consequências

**Positivas**

- O que a classe faz está escrito nela. Sem código gerado escondido.
- Um import de `lombok` nem compila: a regra é garantida pelo compilador.
- Uma dependência e um processador de anotações a menos no build.

**Negativas**

- Mais código nas entidades JPA, que precisam de construtor vazio, getters e setters.
- `equals` e `hashCode` escritos à mão podem ter erro. Cada entidade do modelo precisa de teste para eles.
