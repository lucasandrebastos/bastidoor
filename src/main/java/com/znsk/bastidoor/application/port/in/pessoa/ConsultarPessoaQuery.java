package com.znsk.bastidoor.application.port.in.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;

public interface ConsultarPessoaQuery {

    /** Lança PessoaNaoEncontradaException se não houver pessoa com esse id. */
    Pessoa consultar(PessoaId id);
}
