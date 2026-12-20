## O que entrou

<!-- Etapa do plano e casos de uso deste PR. Ex.: Etapa 5, AdiarTarefaUseCase e RemoverTarefaUseCase -->

## Regras de negócio cobertas

<!-- Códigos RN de docs/dominio.md e o teste que cobre cada um -->

- RN-xx: `NomeDoTeste`

## Checklist do caso de uso

- [ ] A regra está em `docs/dominio.md` com código RN
- [ ] O teste da regra foi escrito antes do código, no domínio e no serviço
- [ ] O comportamento está no domínio, em método com nome do negócio, sem setter público
- [ ] Porta de entrada e comando (`record`) em `application.port.in`
- [ ] O serviço tem `@UseCase`, depende só de portas e do `Clock`, e leva `@Transactional` se escreve
- [ ] Teste do serviço com fakes, sem Spring
- [ ] O adapter de saída mapeia entidade e domínio, e nenhuma entidade JPA sai de `adapter.out.persistence`
- [ ] O controller converte DTO em comando e resultado em DTO
- [ ] As exceções de domínio viram Problem Details com o código HTTP certo
- [ ] Migração Flyway nova, se o banco mudou, sem editar migração já aplicada
- [ ] `docs/api.md`, `docs/modelodedados.md` e ADRs atualizados, se for o caso
- [ ] `./mvnw verify` passa, inclusive o `ArquiteturaTest`

## Para pensar

<!-- A resposta à pergunta "Para pensar" da etapa, com suas palavras -->

## Dúvidas para a revisão

<!-- O que você não tem certeza e quer que a revisão olhe com atenção -->
