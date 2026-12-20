/**
 * Modelo de domínio: entidades e value objects com as regras de negócio (RN-xx de docs/dominio.md).
 *
 * <p>Sem JPA, sem Jackson e sem anotações do Spring. Sem setters públicos: o estado muda por métodos
 * com nome do negócio, como {@code tarefa.adiar(...)} (ADR 0012). Um subpacote por assunto, como
 * {@code model.tarefa}. Os testes de arquitetura conferem essas regras.
 */
package com.znsk.bastidoor.application.domain.model;
