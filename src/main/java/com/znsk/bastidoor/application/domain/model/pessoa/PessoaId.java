package com.znsk.bastidoor.application.domain.model.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;

public record PessoaId (long valor) {
    public PessoaId {

        if (valor<=0){
            throw new DadoInvalidoException("O id da pessoa deve ser positivo");
        }
    }
}
