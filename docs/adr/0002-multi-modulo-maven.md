# 0002. Multi-módulo Maven para garantir as fronteiras

- **Status:** Substituído por [0011](0011-modulo-unico-com-archunit.md)
- **Data:** 2026-12-19

## Contexto

- No hexágono (ADR 0001), o núcleo não pode depender de framework. Mas, num projeto de módulo único, nada impede um `import jakarta.persistence.Entity` no domínio.
- Revisão de código deixa passar esse tipo de erro, ainda mais quando o código é muito.
- Num projeto de estudo, errar sem perceber é pior: o conceito fica fixado do jeito errado.

## Decisão

Dividir o projeto em cinco módulos Maven: `domain`, `application`, `adapter-in-web`, `adapter-out-persistence` e `bootstrap`. Cada um declara só as dependências permitidas, então um import proibido não compila.

## Alternativas consideradas

- **Módulo único com pacotes:** mais simples, mas a fronteira depende só de disciplina.
- **Módulo único com ArchUnit:** a regra vira teste, mas o erro só aparece quando o teste roda, e o Spring continua no classpath do domínio.
- **Módulos do Java (`module-info.java`):** garantia forte, mas briga com a reflexão do Spring e do Hibernate e com o Lombok.

## Consequências

**Positivas**

- Uma dependência errada vira erro de compilação, antes de qualquer revisão.
- O pom de cada módulo mostra, de forma explícita, o que ele pode usar.

**Negativas**

- O pom pai fica mais complexo, e o build, um pouco mais lento.
- Mover uma classe de um módulo para outro dá mais trabalho.
- Não pega erro dentro de um mesmo módulo, como uma regra de negócio escrita no adapter. Para isso existe o ArchUnit da etapa 8 e a revisão.
