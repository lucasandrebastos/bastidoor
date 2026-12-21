package com.znsk.bastidoor.application.port.in.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.NomeArtistico;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CadastrarPessoaCommandTest {

    @Test
    void deveExigirNomeArtistico() {
        assertThatThrownBy(() -> new CadastrarPessoaCommand(null, "Luana", null, null, null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("nome artístico");
    }

    @Test
    void deveAceitarOpcionaisNulos() {
        assertThatCode(() -> new CadastrarPessoaCommand(new NomeArtistico("DJ Lua"), null, null, null, null, null))
                .doesNotThrowAnyException();
    }
}
