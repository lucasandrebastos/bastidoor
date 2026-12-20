package com.znsk.bastidoor;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Ponta a ponta da segurança da fase 1 (ADR 0009), com a aplicação inteira montada.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "bastidoor.seguranca.senha=senha-de-teste")
@AutoConfigureMockMvc
class SegurancaTest {

	@Autowired
	MockMvc mvc;

	@Test
	void healthFicaAbertoSemSenha() throws Exception {
		mvc.perform(get("/actuator/health"))
				.andExpect(status().isOk());
	}

	@Test
	void apiRecusaRequisicaoSemSenha() throws Exception {
		mvc.perform(get("/api/qualquer-coisa"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void apiRecusaSenhaErrada() throws Exception {
		mvc.perform(get("/api/qualquer-coisa").with(httpBasic("coletivo", "senha-errada")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void apiAceitaASenhaDoColetivo() throws Exception {
		// Passa pela segurança e chega ao Spring MVC, que não tem a rota: 404, e não 401.
		mvc.perform(get("/api/qualquer-coisa").with(httpBasic("coletivo", "senha-de-teste")))
				.andExpect(status().isNotFound());
	}

}
