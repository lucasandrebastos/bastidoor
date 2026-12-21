package com.znsk.bastidoor.application.domain.model.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void deveAceitarEmailValido() {
        var email = new Email("lucas@gmail.com");

        assertThat(email.valor()).isEqualTo("lucas@gmail.com");
    }

    @Test
    void deveNormalizarParaMinusculasSemEspacos() {
        var email = new Email("  Lucas@Gmail.COM ");

        assertThat(email.valor()).isEqualTo("lucas@gmail.com");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "lucas.com", "lucas@", "@gmail.com", "lucas@gmail", "lucas silva@gmail.com", "@lucas@vinte.com.br"})
    void deveRecusarEmailMalformado(String emailErrado) {
        assertThatThrownBy(() -> new Email(emailErrado))
                .isInstanceOf(DadoInvalidoException.class)
                .hasMessageContaining("e-mail inválido: " + emailErrado);
    }

    @Test
    void doisEmailsComOMesmoValorSaoIguais() {
        assertThat(new Email("lucas@gmail.com")).isEqualTo(new Email("LUCAS@gmail.com"));
    }
}
