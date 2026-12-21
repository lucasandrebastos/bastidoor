package com.znsk.bastidoor.application.domain.service.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.PessoaNaoEncontradaException;
import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;
import com.znsk.bastidoor.application.port.in.pessoa.ConsultarPessoaQuery;
import com.znsk.bastidoor.application.port.out.pessoa.PessoaRepository;
import com.znsk.bastidoor.common.UseCase;

@UseCase
public class ConsultarPessoaService implements ConsultarPessoaQuery {

    private final PessoaRepository pessoas;

    public ConsultarPessoaService(PessoaRepository pessoas) {
        this.pessoas = pessoas;
    }

    @Override
    public Pessoa consultar(PessoaId id) {
        return pessoas.buscarPorId(id).orElseThrow(() -> new PessoaNaoEncontradaException(id));
    }
}
