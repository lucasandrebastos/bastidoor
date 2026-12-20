# 0009. Acesso da fase 1 por senha única

- **Status:** Aceito
- **Data:** 2026-12-19

## Contexto

- A fase 1 é para o próprio coletivo usar, e todos veem tudo. Ainda não há cargos nem permissões.
- O spring-boot-starter-security já está no projeto, e sem configuração ele gera uma senha nova a cada vez que a aplicação sobe.
- Login por membro, com cargos, está planejado para a fase 2.

## Decisão

Um usuário só, `coletivo`, com HTTP Basic. A senha vem da variável de ambiente `BASTIDOOR_SENHA`, e sem ela a aplicação não sobe. O `/actuator/health` fica aberto. A configuração mora no adapter de entrada web.

## Alternativas consideradas

- **Sem autenticação:** mais simples, mas expõe os contatos do coletivo para qualquer um com o endereço.
- **Login por membro já na fase 1:** é o destino, mas traz cadastro de senha, recuperação e cargos antes de existir uma tarefa sequer.
- **Login por um provedor externo (Google):** tira a senha do projeto, mas exige configurar um provedor e decidir quem pode entrar, de novo antes da hora.

## Consequências

**Positivas**

- Proteção real com quase nenhum código, e nenhuma senha no repositório.
- O núcleo não sabe que existe login. Na fase 2, só o adapter web muda.

**Negativas**

- Não dá para saber quem fez o quê: todo mundo é o `coletivo`.
- Quando alguém sai do coletivo, a senha precisa ser trocada e repassada a todos.
- HTTP Basic manda a senha em toda requisição. Fora da máquina local, só vale com HTTPS.
