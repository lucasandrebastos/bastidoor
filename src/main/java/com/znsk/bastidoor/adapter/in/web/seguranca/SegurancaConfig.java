package com.znsk.bastidoor.adapter.in.web.seguranca;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Segurança da fase 1: HTTP Basic com o usuário e a senha do coletivo (ADR 0009).
 *
 * <p>Fica no adapter de entrada porque é um detalhe de como o mundo chega à aplicação. O núcleo não
 * sabe que existe login. Na fase 2, com login por membro, só este adapter muda.
 */
@Configuration
@EnableConfigurationProperties(SegurancaProperties.class)
class SegurancaConfig {

	@Bean
	SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
		return http
				.authorizeHttpRequests(acesso -> acesso
						.requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
						.anyRequest().authenticated())
				.httpBasic(Customizer.withDefaults())
				// API sem sessão nem formulário: cada requisição traz a senha, então não há CSRF a proteger.
				.csrf(csrf -> csrf.disable())
				.sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.build();
	}

	@Bean
	PasswordEncoder codificadorDeSenha() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	UserDetailsService usuarioDoColetivo(SegurancaProperties propriedades, PasswordEncoder codificador) {
		var coletivo = User.withUsername(propriedades.usuario())
				.password(codificador.encode(propriedades.senha()))
				.roles("COLETIVO")
				.build();
		return new InMemoryUserDetailsManager(coletivo);
	}

}
