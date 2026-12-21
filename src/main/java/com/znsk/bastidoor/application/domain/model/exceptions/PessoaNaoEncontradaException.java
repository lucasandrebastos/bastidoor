package com.znsk.bastidoor.application.domain.model.exceptions;

import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;

public class PessoaNaoEncontradaException extends RuntimeException {
    public PessoaNaoEncontradaException(PessoaId id) {
        super("Não existe pessoa com o id " + id.valor());
    }
}
