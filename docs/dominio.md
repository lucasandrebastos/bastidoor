# Domínio

Este documento reúne a linguagem do Bastidoor, os agregados e as regras de negócio da fase 1. O código usa os mesmos termos: se uma palavra daqui não aparece no código, ou o código usa outra para a mesma ideia, um dos dois está errado.

## Glossário

| Termo | Significado |
| --- | --- |
| Coletivo | O grupo que usa o Bastidoor. Na fase 1 existe um só, e ele não é uma tabela |
| Pessoa | Qualquer contato do coletivo: membro, DJ convidado, parceiro. É quem pode ser mencionado |
| Membro | Uma pessoa que faz parte do coletivo, com área principal e status. Só membro pode ser responsável |
| Responsável | O membro que responde por uma tarefa ou, no caso do responsável geral, por um evento |
| Local | O lugar que sedia eventos, com endereço e capacidade |
| Evento | Uma festa ou ação do coletivo, com data, local e responsável geral |
| Sprint | O período de preparação de um evento: começa quando o evento é criado e termina na data do evento |
| Tarefa | Algo a fazer, com prazo e responsável, ligada a um evento ou geral do coletivo |
| Prazo | A data em que a tarefa deve ser entregue |
| Entrega | Uma tarefa vista pelo calendário, no dia do seu prazo |
| Adiamento | Mudança do prazo de uma tarefa para uma data posterior, pedida por alguém, com motivo |
| Antecipação por evento | Mudança do prazo para uma data anterior, feita pelo sistema quando o evento é antecipado |
| Histórico de prazo | A lista de adiamentos e antecipações de uma tarefa |
| Menção | Referência a uma pessoa dentro do texto de uma tarefa |
| Situação do prazo | Se a tarefa está no prazo, vence hoje, está atrasada, ou foi concluída no prazo ou com atraso. É calculada, nunca guardada |
| Ocupação | Público realizado dividido pela capacidade do local. É calculada, nunca guardada |
| Line-up | A lista de DJs que tocam num evento, com ordem, horário e cachê |
| Cachê | O valor combinado com um DJ para uma noite |
| Lançamento | Uma receita ou despesa, prevista ou realizada, do coletivo ou de um evento |

## Agregados

Cada agregado é salvo e carregado inteiro, e um agregado se refere a outro só pelo id.

| Agregado | Raiz | Contém | Referencia |
| --- | --- | --- | --- |
| Pessoa | `Pessoa` | nome artístico, nome real, estilos, links, contatos | — |
| Membro | `Membro` | área principal, status | `PessoaId` |
| Local | `Local` | nome, endereço, capacidade | — |
| Evento | `Evento` | status, data, horários, orçamento, público | `LocalId`, `MembroId` |
| Tarefa | `Tarefa` | status, prioridade, área, prazo, histórico de prazo, menções | `EventoId`, `MembroId`, `PessoaId` (menções) |
| Line-up | `LineUp` | ordem, horário, cachê, status | `EventoId`, `PessoaId` |
| Lançamento | `Lancamento` | tipo, categoria, valores, status, datas | `EventoId`, `LineUpId` |

## Regras de negócio

Os testes citam o código da regra no nome, como `deveRecusarAdiamentoDepoisDaDataDoEvento_RN02`. Uma regra nova recebe o próximo número livre, e uma regra que deixa de valer é riscada, nunca renumerada.

### Tarefa

| Código | Regra |
| --- | --- |
| RN-01 | Toda tarefa tem prazo. Se é de um evento, o prazo padrão é a data do evento |
| RN-02 | O prazo de uma tarefa de evento nunca passa da data do evento |
| RN-03 | Adiar leva o prazo para uma data posterior à atual, respeita a RN-02 e registra no histórico o prazo anterior, o novo, quando e o motivo |
| RN-04 | Tarefa feita ou removida não pode ser adiada |
| RN-05 | Concluir registra `concluida_em` com a data de hoje. Reabrir limpa |
| RN-06 | Remover é lógico: grava `removida_em`, e a tarefa some das listagens e do calendário |
| RN-07 | A situação do prazo é calculada, conforme a tabela da seção “Situação do prazo” |
| RN-08 | O texto da tarefa menciona pessoas por um token como `@[DJ Fulano](pessoa:42)`. Toda pessoa mencionada precisa existir, seja membro ou não |

### Membro

| Código | Regra |
| --- | --- |
| RN-09 | Uma pessoa tem no máximo um membro |
| RN-10 | Só membro com status Ativo recebe tarefa ou evento. O que já estava com um membro que deixou de ser Ativo continua com ele até alguém reatribuir |

### Evento

| Código | Regra |
| --- | --- |
| RN-11 | A sprint de um evento começa na criação (`criado_em`) e termina na data do evento |
| RN-12 | Antecipar a data do evento puxa as tarefas abertas com prazo posterior para a nova data, e cada uma ganha uma linha no histórico com o motivo “evento antecipado” |
| RN-13 | Ocupação é o público realizado dividido pela capacidade do local, calculada na consulta |
| RN-15 | O status do evento avança um passo por vez (Ideia → Planejamento → Produção → Divulgação → Confirmado → Realizado) e pode voltar um passo para corrigir. Cancelado vale a partir de qualquer status antes de Realizado. Realizado e Cancelado são finais |
| RN-16 | Um evento pode ser criado com data no passado, para importar o histórico do Notion, mas nesse caso nasce Realizado ou Cancelado e não aceita tarefas abertas |

### Calendário

| Código | Regra |
| --- | --- |
| RN-14 | No calendário, cada responsável com entrega no dia aparece uma vez. O subícone mostra o status menos avançado entre as tarefas dele no dia (a fazer, depois fazendo, depois feita) |

### Line-up e lançamento

As regras entram na etapa 7 do plano, antes do código.

## Situação do prazo

| Situação | Quando |
| --- | --- |
| No prazo | Tarefa aberta e hoje é antes do prazo |
| Vence hoje | Tarefa aberta e hoje é o prazo |
| Atrasada | Tarefa aberta e hoje é depois do prazo |
| Concluída no prazo | Tarefa feita, com `concluida_em` no prazo ou antes |
| Concluída com atraso | Tarefa feita, com `concluida_em` depois do prazo |

Tarefa aberta é a que está A fazer ou Fazendo e não foi removida.

## Valores permitidos

O banco e a API guardam o código. O rótulo em português é papel do adapter web.

| Campo | Códigos |
| --- | --- |
| Status da tarefa | `A_FAZER`, `FAZENDO`, `FEITA` |
| Prioridade | `BAIXA`, `MEDIA`, `ALTA`, `URGENTE` |
| Área (tarefa e membro) | `PRODUCAO`, `COMUNICACAO`, `ARTISTICO`, `FINANCEIRO`, `ADMINISTRACAO`, `TECNICA`, `CENOGRAFIA` |
| Status do membro | `ATIVO`, `INATIVO`, `AFASTADO` |
| Status do evento | `IDEIA`, `PLANEJAMENTO`, `PRODUCAO`, `DIVULGACAO`, `CONFIRMADO`, `REALIZADO`, `CANCELADO` |
| Tipo de alteração de prazo | `ADIAMENTO`, `ANTECIPACAO_POR_EVENTO` |
| Estilo | `HOUSE`, `TECHNO`, `ACID_HOUSE`, `PROGRESSIVE_HOUSE`, `ELECTRO`, `BREAKBEAT`, `TRANCE`, `MINIMAL`, `DISCO`, `TECH_HOUSE`, `EXPERIMENTAL`, `OUTROS` |
| Status do line-up | `PROSPECTADO`, `CONTATADO`, `EM_NEGOCIACAO`, `CONFIRMADO`, `RECUSADO` |
| Tipo de lançamento | `RECEITA`, `DESPESA` |
| Status do lançamento | `PREVISTO`, `CONFIRMADO`, `PAGO`, `RECEBIDO`, `CANCELADO` |
| Forma de pagamento | `PIX`, `DINHEIRO`, `CARTAO`, `TRANSFERENCIA`, `BOLETO`, `OUTRO` |
