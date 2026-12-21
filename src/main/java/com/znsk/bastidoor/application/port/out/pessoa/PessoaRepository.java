package com.znsk.bastidoor.application.port.out.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;

import java.util.List;
import java.util.Optional;


public interface PessoaRepository {


    Pessoa salvar(Pessoa pessoa);

    Optional<Pessoa> buscarPorId(PessoaId id);


    List<Pessoa> buscarPorTrechoDoNome(String trecho);
}
