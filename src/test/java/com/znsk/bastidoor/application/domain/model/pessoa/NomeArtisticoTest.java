package com.znsk.bastidoor.application.domain.model.pessoa;
import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NomeArtisticoTest {

    @Test
    void deveTirarEspacosDasPontas() {
        // Arrange e act numa linha só: criar o objeto já é a ação.
        var nome = new NomeArtistico("  DJ Lua  ");

        // Assert: confere o resultado.
        assertThat(nome.valor()).isEqualTo("DJ Lua");
    }

    @Test
    void deveManterEspacosDoMeio() {
        assertThat(new NomeArtistico("DJ  Lua").valor()).isEqualTo("DJ  Lua");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void deveRecusarNomeEmBranco(String emBranco) {
        // assertThatThrownBy recebe uma lambda (o código que deve falhar),
        // a executa e confere a exceção lançada.
        assertThatThrownBy(() -> new NomeArtistico(emBranco))
                .isInstanceOf(DadoInvalidoException.class)
                .hasMessageContaining("O nome artístico da pessoa é obrigatório");
    }

    @Test
    void doisNomesComOMesmoValorSaoIguais() {

        assertThat(new NomeArtistico("DJ Lua")).isEqualTo(new NomeArtistico(" DJ Lua "));
    }

    @Test
    void deveRecusarNomeMaiorQue100Caracteres() {
        String texto = "a".repeat(101);

        assertThatThrownBy(() -> new NomeArtistico(texto))
                .isInstanceOf(DadoInvalidoException.class)
                .hasMessageContaining("O nome artístico não pode ultrapassar 100 caracteres");

    }

    @Test
    void deveAceitarNomeComExatamente100Caracteres() {
        String texto = "a".repeat(100);

        assertThat(new NomeArtistico(texto).valor()).isEqualTo(texto);
    }

    @Test
    void naoDeveContarOsEspacosDasPontasNoLimite() {
        String texto = "a".repeat(99);

        assertThat(new NomeArtistico("  " + texto + "  ").valor()).isEqualTo(texto);
    }
}
