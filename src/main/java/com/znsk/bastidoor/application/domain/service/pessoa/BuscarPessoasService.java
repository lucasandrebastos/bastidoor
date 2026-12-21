package com.znsk.bastidoor.application.domain.service.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.port.in.pessoa.BuscarPessoasQuery;
import com.znsk.bastidoor.application.port.out.pessoa.PessoaRepository;
import com.znsk.bastidoor.common.UseCase;

import java.util.List;

@UseCase
public class BuscarPessoasService implements BuscarPessoasQuery {

    private final PessoaRepository pessoas;

    public BuscarPessoasService(PessoaRepository pessoas) {
        this.pessoas = pessoas;
    }

    @Override
    public List<Pessoa> buscar(String trecho) {
        return pessoas.buscarPorTrechoDoNome(trecho.strip());
    }
}
