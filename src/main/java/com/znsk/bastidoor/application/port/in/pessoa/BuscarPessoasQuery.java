package com.znsk.bastidoor.application.port.in.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;

import java.util.List;

public interface BuscarPessoasQuery {

    /** Pessoas com o trecho em qualquer parte do nome artístico, para o autocomplete de menções. */
    List<Pessoa> buscar(String trecho);
}
