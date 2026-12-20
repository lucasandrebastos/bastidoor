package com.znsk.bastidoor.application.domain.model.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class EmailTest {



    @Test
    void deveAceitarEmailValido() {
        var email = new Email("lucas@gmail.com");

        assertThat(email.valor()).isEqualTo("lucas@gmail.com");



    }

    @Test
    void deveNormalizarParaMinusculasSemEspacos(){
        var email = new Email("lucas@gmail.com");
        assertThat(email.valor()).isEqualTo("lucas@gmail.com");
    }


    @ParameterizedTest
    @ValueSource(strings = {"lucas.com", "@lucas@vinte.com.br"})
    void  deveRecusarEmailMalformado(String emailErrado){

        assertThatThrownBy(() -> new Email(emailErrado))
                .isInstanceOf(DadoInvalidoException.class)
                .hasMessageContaining("e-mail inválido: " + emailErrado);

    }
}