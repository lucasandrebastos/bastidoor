package com.znsk.bastidoor.application.domain.model.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PessoaIdTest {

    private static PessoaId umPessoaId() {
        return new PessoaId(1);
    }

    private static PessoaId umPessoaIdZero() {
        return new PessoaId(0);
    }

    private static PessoaId umPessoaIdNegativo() {
        return new PessoaId(-5);
    }


    @Test
    void deveAceitarValorPositivo() {
        assertThat(umPessoaId().valor()).isGreaterThan(0);

    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void deveRecusarIdZeroOuNegativo(Long id) {


        assertThatThrownBy(() -> new PessoaId(id))
                .isInstanceOf(DadoInvalidoException.class)
                .hasMessageContaining("O id da pessoa deve ser positivo");

    }

    @Test
    void doisIdsComOMesmoValorSaoIguais() {
        var a = umPessoaId();
        var b = umPessoaId();

        assertThat(a).isEqualTo(b);

    }
}