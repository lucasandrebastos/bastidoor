package com.znsk.bastidoor.application.domain.service.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.PessoaNaoEncontradaException;
import com.znsk.bastidoor.application.domain.model.pessoa.NomeArtistico;
import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;
import com.znsk.bastidoor.application.port.out.pessoa.PessoaRepositoryEmMemoria;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConsultarPessoaServiceTest {

    private final PessoaRepositoryEmMemoria pessoas = new PessoaRepositoryEmMemoria();
    private final ConsultarPessoaService servico = new ConsultarPessoaService(pessoas);

    @Test
    void deveDevolverAPessoaQuandoExistir() {
        var salva = pessoas.salvar(Pessoa.cadastrar(new NomeArtistico("DJ Lua"), null, null, null, null, null));

        assertThat(servico.consultar(salva.id())).isEqualTo(salva);
    }

    @Test
    void deveAvisarQuandoAPessoaNaoExistir() {
        assertThatThrownBy(() -> servico.consultar(new PessoaId(999)))
                .isInstanceOf(PessoaNaoEncontradaException.class)
                .hasMessageContaining("999");
    }
}
