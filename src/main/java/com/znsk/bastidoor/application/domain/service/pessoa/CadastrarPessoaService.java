package com.znsk.bastidoor.application.domain.service.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;
import com.znsk.bastidoor.application.port.in.pessoa.CadastrarPessoaCommand;
import com.znsk.bastidoor.application.port.in.pessoa.CadastrarPessoaUseCase;
import com.znsk.bastidoor.application.port.out.pessoa.PessoaRepository;
import com.znsk.bastidoor.common.UseCase;
import org.springframework.transaction.annotation.Transactional;

@UseCase
public class CadastrarPessoaService implements CadastrarPessoaUseCase {

    private final PessoaRepository pessoas;

    public CadastrarPessoaService(PessoaRepository pessoas) {
        this.pessoas = pessoas;
    }

    @Override
    @Transactional
    public PessoaId cadastrar(CadastrarPessoaCommand comando) {
        var pessoa = Pessoa.cadastrar(comando.nomeArtistico(), comando.nomeReal(), comando.email(),
                comando.estilos(), comando.links(), comando.telefone());

        return pessoas.salvar(pessoa).id();
    }
}
