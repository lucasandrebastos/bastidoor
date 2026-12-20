/**
 * Adapter de saída de persistência: entidades JPA, repositórios Spring Data e as classes que
 * implementam as portas de saída, anotadas com {@code @PersistenceAdapter}.
 *
 * <p>Nenhuma entidade JPA sai deste pacote. As migrações do Flyway ficam em
 * {@code src/main/resources/db/migration}. Um subpacote por assunto.
 */
package com.znsk.bastidoor.adapter.out.persistence;
