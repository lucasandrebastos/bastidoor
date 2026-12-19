# Modelo de dados da fase 1

A fase 1 usa sete tabelas em PostgreSQL, para um coletivo só. Este desenho é a base da primeira migração do Flyway. A fase 1 é enxuta, para o próprio coletivo usar: sem login, cargos, cobrança nem tabela de coletivo.

## Diagrama entidade-relacionamento

Cada seta liga uma chave estrangeira ao registro de origem. Fornecedor, conteúdo, material de acervo, reunião, login com permissões, cobrança e a tabela de coletivo, para atender vários coletivos, ficam para a fase 2.

```mermaid
erDiagram
    pessoa ||--o| membro : "pode ser"
    membro |o--o{ evento : "responsavel geral"
    membro |o--o{ tarefa : responsavel
    local |o--o{ evento : sedia
    evento |o--o{ tarefa : tem
    evento ||--o{ line_up : tem
    pessoa ||--o{ line_up : "toca em"
    evento |o--o{ lancamento : gera
    line_up |o--o{ lancamento : "paga cache"

    pessoa {
        bigint id PK
        text nome_artistico
        text nome_real
        text[] estilos
        text spotify
        text soundcloud
        text instagram
        text youtube
        text telefone
        text email
    }
    membro {
        bigint id PK
        bigint pessoa_id FK, UK
        text area_principal
        text status
    }
    local {
        bigint id PK
        text nome
        text endereco
        int capacidade
    }
    evento {
        bigint id PK
        bigint local_id FK
        bigint responsavel_id FK
        text nome
        text status
        date data_evento
        time horario_inicio
        time horario_termino
        numeric orcamento_previsto
        int publico_esperado
        int publico_realizado
        text observacoes
    }
    tarefa {
        bigint id PK
        bigint evento_id FK
        bigint responsavel_id FK
        text titulo
        text descricao
        text status
        text prioridade
        text area
        date prazo
        date concluida_em
    }
    line_up {
        bigint id PK
        bigint evento_id FK
        bigint pessoa_id FK
        int ordem
        time horario_inicio
        time horario_termino
        numeric cache_combinado
        text status
    }
    lancamento {
        bigint id PK
        bigint evento_id FK
        bigint line_up_id FK
        text tipo
        text categoria
        text descricao
        numeric valor_previsto
        numeric valor_real
        text status
        date vencimento
        date pago_em
        text forma_pagamento
    }
```

Com um coletivo só, membro é a extensão de pessoa para quem faz parte do coletivo: guarda a área principal e o status, e há no máximo um membro por pessoa. O responsável geral do evento aponta para membro, não para pessoa. O cachê de um DJ, quando pago, vira um lançamento ligado ao line-up. Um DJ convidado é uma pessoa sem membro no coletivo, e o residente é uma pessoa com membro, então nenhum campo extra separa os dois.

## Dicionário de dados

A tabela traz só as colunas que precisam de explicação. Valores permitidos vêm dos bancos do Notion. Trechos marcados com “Proposta” ainda não foram combinados.

| Tabela | Coluna | O que guarda |
| --- | --- | --- |
| todas | id, criado\_em, atualizado\_em | Proposta: chave primária e datas de controle em toda tabela |
| pessoa | nome\_artistico | O nome principal, mostrado em todas as telas. Proposta: quem não tem nome artístico usa o nome pelo qual o coletivo o conhece |
| pessoa | nome\_real | Opcional. Usado em contrato e pagamento |
| pessoa | estilos | Os estilos musicais do DJ, vários num campo só: House, Techno, Acid House, Progressive House, Electro, Breakbeat, Trance, Minimal, Disco, Tech House, Experimental ou Outros. Proposta: lista de texto no PostgreSQL, com índice para filtrar por estilo |
| pessoa | spotify, soundcloud, instagram, youtube | Os links do DJ, uma coluna opcional para cada um |
| pessoa | telefone, email | Contatos opcionais. O e-mail não serve de login |
| membro | pessoa\_id | A pessoa que faz parte do coletivo. Proposta: único, para a pessoa ter no máximo um membro |
| membro | area\_principal | Produção, Comunicação, Artístico, Financeiro, Administração, Técnica ou Cenografia |
| membro | status | Ativo, Inativo ou Afastado |
| local | endereco, capacidade | Endereço e capacidade do lugar. O evento guarda só o local\_id |
| evento | status | Ideia, Planejamento, Produção, Divulgação, Confirmado, Realizado ou Cancelado |
| evento | horario\_inicio, horario\_termino | Horários do evento |
| evento | responsavel\_id | Membro responsável geral |
| evento | orcamento\_previsto | Orçamento previsto, em reais |
| evento | publico\_esperado, publico\_realizado | Base para medir e planejar os próximos eventos |
| evento | ocupação | Não é coluna: público realizado dividido pela capacidade do local, calculado na consulta |
| tarefa | evento\_id | Opcional: a tarefa geral do coletivo, como renovar o domínio do site, fica sem evento |
| tarefa | responsavel\_id | Membro responsável |
| tarefa | status | A fazer, Fazendo ou Feita |
| tarefa | prioridade | Baixa, Média, Alta ou Urgente |
| tarefa | area | Produção, Comunicação, Artístico, Financeiro, Administração, Cenografia ou Técnica |
| tarefa | prazo, concluida\_em | Prazo e data de conclusão. A situação do prazo é calculada na consulta |
| line\_up | pessoa\_id | A pessoa que toca no evento. Liga evento e DJ |
| line\_up | evento\_id + pessoa\_id | Combinação única: o mesmo DJ não aparece duas vezes no mesmo evento |
| line\_up | ordem, horario\_inicio, horario\_termino | Posição e horário do set na noite |
| line\_up | cache\_combinado | Cachê acertado para aquela noite. Quando é pago, vira um lançamento ligado a este line-up |
| line\_up | status | Prospectado, Contatado, Em negociação, Confirmado ou Recusado, como no funil do Notion |
| lancamento | evento\_id | Opcional: o lançamento geral do coletivo, como a hospedagem do site, fica sem evento |
| lancamento | line\_up\_id | Opcional: preenchido quando o lançamento é o cachê de um DJ |
| lancamento | tipo | Receita ou Despesa |
| lancamento | categoria | As categorias do Notion, como Ingressos, Bar, Patrocínio e Cachês |
| lancamento | valor\_previsto | O que se estima ganhar ou gastar |
| lancamento | valor\_real | O que de fato aconteceu. Fica vazio até acontecer, e a diferença para o previsto mede o erro da estimativa |
| lancamento | valor\_previsto, valor\_real | Proposta: sempre positivos, e o tipo define se soma ou subtrai |
| lancamento | status | Previsto, Confirmado, Pago, Recebido ou Cancelado |
| lancamento | vencimento, pago\_em, forma\_pagamento | Datas de vencimento e de pagamento, e Pix, Dinheiro, Cartão, Transferência, Boleto ou Outro |

## Regras do modelo e pontos em aberto

Seis regras guiam o desenho:

1. **Um coletivo só, por enquanto.** A fase 1 não tem tabela de coletivo. Na fase 2 ela volta, com um coletivo\_id nas tabelas, e a plataforma passa a atender vários coletivos.
2. **Cada informação mora num lugar só.** Por isso local e pessoa são tabelas próprias, e o endereço se corrige uma vez só.
3. **O que se calcula não se guarda.** Ocupação, situação do prazo e valor assinado saem de consultas.
4. **O banco é versionado.** O diagrama fica em Mermaid no repositório, e as migrações do Flyway são a fonte de verdade.
5. **A assinatura é do coletivo.** Na fase 2, junto com login e cargos, o membro com papel de dono paga, e planos por faixa de membros definem o preço. A fase 1 não tem cobrança.
6. **O acesso da fase 1 é por uma senha só.** Quem conhece a senha do coletivo entra e vê tudo. A senha fica em variável de ambiente, nunca no código. Proposta: o sistema só responde por HTTPS, e a senha é trocada quando alguém sai do coletivo.

Pontos em aberto:

- [ ] Conteúdo e redes sociais ficam na fase 2, junto com fornecedor, acervo e reunião. Na fase 1, a área de Comunicação usa as tarefas.
- [ ] Plano de cobrança, na fase 2: quais faixas de número de membros e quais preços?
