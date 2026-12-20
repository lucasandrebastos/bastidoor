# 0010. API REST antes do front

- **Status:** Aceito
- **Data:** 2026-12-19

## Contexto

- O calendário é a tela principal do Bastidoor, mas o foco da fase 1 é acertar as regras e praticar o hexágono.
- Um front junto com o back divide a atenção e aumenta o escopo de cada etapa.
- No hexágono (ADR 0001), a interface com o usuário é só mais um adapter de entrada.

## Decisão

A fase 1 entrega só uma API REST. O front do calendário vem depois, como um adapter de entrada novo consumindo a mesma API.

## Alternativas consideradas

- **Thymeleaf com HTMX no mesmo projeto:** tela de verdade desde cedo e dois adapters de entrada para comparar, mas dobra o trabalho de cada etapa.
- **Uma SPA (React com Vite) em paralelo:** é o front mais provável no fim, mas traz outra stack para aprender ao mesmo tempo que o padrão.

## Consequências

**Positivas**

- Cada etapa termina com algo testável de ponta a ponta, via `curl` ou testes.
- Quando o front chegar, ele prova na prática que a UI é só mais um adapter.

**Negativas**

- O coletivo não usa o calendário antes do front existir.
- O desenho da API pode precisar de ajustes quando o front revelar o que a tela precisa de verdade.
