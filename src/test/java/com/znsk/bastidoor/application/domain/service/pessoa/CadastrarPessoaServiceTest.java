package com.znsk.bastidoor.application.domain.service.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Email;
import com.znsk.bastidoor.application.domain.model.pessoa.Estilo;
import com.znsk.bastidoor.application.domain.model.pessoa.Links;
import com.znsk.bastidoor.application.domain.model.pessoa.NomeArtistico;
import com.znsk.bastidoor.application.port.in.pessoa.CadastrarPessoaCommand;
import com.znsk.bastidoor.application.port.out.pessoa.PessoaRepositoryEmMemoria;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CadastrarPessoaServiceTest {

    private final PessoaRepositoryEmMemoria pessoas = new PessoaRepositoryEmMemoria();
    private final CadastrarPessoaService servico = new CadastrarPessoaService(pessoas);

    @Test
    void deveSalvarAPessoaComOsDadosDoComando() {
        var comando = new CadastrarPessoaCommand(new NomeArtistico("DJ Lua"), "Luana da Silva",
                new Email("lua@coletivo.com"), Set.of(Estilo.HOUSE), new Links("spotify", null, null, null), "11 99999-0000");

        var id = servico.cadastrar(comando);

        var salva = pessoas.buscarPorId(id).orElseThrow();
        assertThat(salva.nomeArtistico()).isEqualTo(comando.nomeArtistico());
        assertThat(salva.nomeReal()).isEqualTo(comando.nomeReal());
        assertThat(salva.email()).isEqualTo(comando.email());
        assertThat(salva.estilos()).isEqualTo(comando.estilos());
        assertThat(salva.links()).isEqualTo(comando.links());
        assertThat(salva.telefone()).isEqualTo(comando.telefone());
    }
}
