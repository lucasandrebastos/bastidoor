# Roadmap

## Fase 1: o coletivo usando

Um coletivo só, API REST, acesso por uma senha. O andamento segue as etapas do [plano de implementação](plano-de-implementacao.md).

| Etapa | Assunto | Situação |
| --- | --- | --- |
| 0 | Preparação e documentos de base | Em andamento |
| 1 | Esqueleto multi-módulo, segurança e CI | A fazer |
| 2 | Pessoa | A fazer |
| 3 | Membro | A fazer |
| 4 | Local e evento | A fazer |
| 5 | Tarefa | A fazer |
| 6 | Calendário | A fazer |
| 7 | Line-up e lançamento | A fazer |
| 8 | Endurecimento e fechamento | A fazer |

## Fase 2: vários coletivos

Tudo aqui depende de a fase 1 estar em uso. A ordem ainda não foi definida.

| Tema | O que muda |
| --- | --- |
| Vários coletivos | A tabela de coletivo volta, com `coletivo_id` nas tabelas |
| Login e cargos | Cada membro entra com o próprio acesso, no lugar da senha única, e os cargos definem permissões |
| Cobrança | A assinatura é do coletivo: o membro com papel de dono paga, e planos por faixa de membros definem o preço |
| Front do calendário | Um adapter de entrada novo consumindo a API |
| Foto da pessoa | O ícone do calendário passa das iniciais para uma foto, com uma porta de armazenamento de arquivos |
| Fornecedor, acervo e reunião | Tabelas novas do Notion que ficaram fora da fase 1 |
| Conteúdo e redes sociais | Na fase 1, a área de Comunicação usa as tarefas |

## Pontos em aberto

- [ ] Cobrança: quais faixas de número de membros e quais preços?
- [ ] Paginação nas listagens, se o volume passar do que os filtros resolvem.
