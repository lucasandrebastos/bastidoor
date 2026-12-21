package com.znsk.bastidoor.application.domain.service.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.NomeArtistico;
import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.port.out.pessoa.PessoaRepositoryEmMemoria;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BuscarPessoasServiceTest {

    private final PessoaRepositoryEmMemoria pessoas = new PessoaRepositoryEmMemoria();
    private final BuscarPessoasService servico = new BuscarPessoasService(pessoas);

    @Test
    void deveBuscarIgnorandoEspacosNasPontasDoTrecho() {
        var lua = pessoas.salvar(Pessoa.cadastrar(new NomeArtistico("DJ Lua"), null, null, null, null, null));
        pessoas.salvar(Pessoa.cadastrar(new NomeArtistico("DJ Sol"), null, null, null, null, null));

        assertThat(servico.buscar("  lua ")).containsExactly(lua);
    }
}
