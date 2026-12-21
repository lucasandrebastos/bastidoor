package com.znsk.bastidoor.application.port.in.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;

public interface CadastrarPessoaUseCase {

    PessoaId cadastrar(CadastrarPessoaCommand comando);
}
