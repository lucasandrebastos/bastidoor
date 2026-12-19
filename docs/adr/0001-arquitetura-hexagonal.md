# 0001. Arquitetura hexagonal

- **Status:** Aceito
- **Data:** 2026-12-19

## Contexto

- O valor do Bastidoor está nas regras de negócio (prazo, histórico, status do evento), e elas vão crescer.
- As bordas ainda vão mudar: o front vem depois da API, e a fase 2 traz login, cobrança e fotos.
- No desenho em camadas comum do Spring, o serviço depende do repositório e da entidade JPA. A regra fica presa ao banco e só é testada com Spring no ar.
- O projeto também serve para estudar o padrão.

## Decisão

Usar arquitetura hexagonal: o núcleo (domínio e casos de uso) não depende de framework e fala com o mundo só por portas. Os adapters implementam as portas, e as dependências apontam sempre para o núcleo.

## Alternativas consideradas

- **Camadas (controller → service → repository):** mais simples e conhecida, mas o negócio depende da infraestrutura.
- **Clean Architecture:** mesma ideia, com mais camadas do que o projeto precisa.
- **Spring Modulith:** separa um assunto de outro, mas não separa negócio de infraestrutura.

## Consequências

**Positivas**

- Regras testadas sem Spring e sem banco.
- Front, login, fotos e cobrança entram como adapters novos, sem mexer no domínio.

**Negativas**

- Mais classes e mapeamento: a mesma tarefa existe na web, no domínio e na persistência.
- Cadastros simples, como Local, pagam o mesmo custo de Tarefa.
- O padrão sozinho não impede uma dependência errada. Isso fica com o ADR 0002.
