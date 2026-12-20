/**
 * Serviços dos casos de uso: implementam as portas de entrada, carregam pelas portas de saída, chamam
 * o modelo e salvam.
 *
 * <p>Cada serviço é anotado com {@code @UseCase} e, quando escreve, com {@code @Transactional}
 * (ADR 0012 e ADR 0013). Um serviço por caso de uso. Não conhecem nenhum adapter.
 */
package com.znsk.bastidoor.application.domain.service;
