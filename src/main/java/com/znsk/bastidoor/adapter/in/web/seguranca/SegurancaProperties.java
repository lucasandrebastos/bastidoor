package com.znsk.bastidoor.adapter.in.web.seguranca;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Credenciais de acesso da fase 1: um usuário só, com a senha do coletivo (ADR 0009).
 *
 * <p>A senha vem da variável de ambiente {@code BASTIDOOR_SENHA} e nunca entra no código. Se ela
 * estiver vazia, a validação impede a aplicação de subir.
 */
@Validated
@ConfigurationProperties("bastidoor.seguranca")
public record SegurancaProperties(
		@NotBlank(message = "defina o usuário do coletivo") String usuario,
		@NotBlank(message = "defina a variável de ambiente BASTIDOOR_SENHA") String senha) {
}
