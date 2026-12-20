package com.znsk.bastidoor.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

/**
 * Marca um adapter de saída de persistência, que implementa uma porta de saída.
 *
 * <p>É um {@link Component} do Spring com nome de papel no hexágono: o Spring registra a classe como
 * bean, e quem lê o código sabe qual peça ela é (ADR 0012).
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface PersistenceAdapter {

	/**
	 * Nome do bean, se for preciso um diferente do padrão.
	 */
	@AliasFor(annotation = Component.class)
	String value() default "";

}
