package com.znsk.bastidoor.application.port.out.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Email;
import com.znsk.bastidoor.application.domain.model.pessoa.Estilo;
import com.znsk.bastidoor.application.domain.model.pessoa.Links;
import com.znsk.bastidoor.application.domain.model.pessoa.NomeArtistico;
import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * O que toda implementação de PessoaRepository precisa cumprir. O fake e o adapter JPA herdam estes
 * testes, e assim o fake não promete nada que o banco não faça.
 */
public abstract class PessoaRepositoryContrato {

    protected abstract PessoaRepository repositorio();

    private static Pessoa umaPessoa(String nome) {
        return Pessoa.cadastrar(new NomeArtistico(nome), "Luana da Silva", new Email("lua@coletivo.com"),
                Set.of(Estilo.HOUSE, Estilo.DISCO), new Links("spotify", null, "instagram", null), "11 99999-0000");
    }

    @Test
    void salvarDeveGerarIdsDiferentes() {
        var lua = repositorio().salvar(umaPessoa("DJ Lua"));
        var sol = repositorio().salvar(umaPessoa("DJ Sol"));

        assertThat(lua.id()).isNotNull();
        assertThat(sol.id()).isNotNull().isNotEqualTo(lua.id());
    }

    @Test
    void deveDevolverTodosOsCamposDepoisDeSalvar() {
        var id = repositorio().salvar(umaPessoa("DJ Lua")).id();

        var achada = repositorio().buscarPorId(id).orElseThrow();

        // Campo a campo, porque o equals de Pessoa só compara o id.
        assertThat(achada.id()).isEqualTo(id);
        assertThat(achada.nomeArtistico()).isEqualTo(new NomeArtistico("DJ Lua"));
        assertThat(achada.nomeReal()).isEqualTo("Luana da Silva");
        assertThat(achada.email()).isEqualTo(new Email("lua@coletivo.com"));
        assertThat(achada.estilos()).containsExactlyInAnyOrder(Estilo.HOUSE, Estilo.DISCO);
        assertThat(achada.links()).isEqualTo(new Links("spotify", null, "instagram", null));
        assertThat(achada.telefone()).isEqualTo("11 99999-0000");
    }

    @Test
    void deveSalvarPessoaSoComONomeArtistico() {
        var pessoa = Pessoa.cadastrar(new NomeArtistico("DJ Lua"), null, null, null, null, null);

        var achada = repositorio().buscarPorId(repositorio().salvar(pessoa).id()).orElseThrow();

        assertThat(achada.nomeReal()).isNull();
        assertThat(achada.email()).isNull();
        assertThat(achada.telefone()).isNull();
        assertThat(achada.estilos()).isEmpty();
        assertThat(achada.links()).isEqualTo(Links.NENHUM);
    }

    @Test
    void salvarPessoaExistenteDeveAtualizar() {
        var pessoa = repositorio().salvar(umaPessoa("DJ Lua"));
        pessoa.renomear(new NomeArtistico("Lua Nova"));

        var atualizada = repositorio().salvar(pessoa);

        assertThat(atualizada.id()).isEqualTo(pessoa.id());
        assertThat(repositorio().buscarPorId(pessoa.id()).orElseThrow().nomeArtistico())
                .isEqualTo(new NomeArtistico("Lua Nova"));
    }

    @Test
    void naoDeveGuardarMudancaQueNaoFoiSalva() {
        var pessoa = repositorio().salvar(umaPessoa("DJ Lua"));

        pessoa.renomear(new NomeArtistico("Lua Nova"));

        assertThat(repositorio().buscarPorId(pessoa.id()).orElseThrow().nomeArtistico())
                .isEqualTo(new NomeArtistico("DJ Lua"));
    }

    @Test
    void buscarPorIdInexistenteDeveVoltarVazio() {
        assertThat(repositorio().buscarPorId(new PessoaId(999_999))).isEmpty();
    }

    @Test
    void buscarPorTrechoDeveAcharNoMeioDoNomeIgnorandoMaiusculas() {
        repositorio().salvar(umaPessoa("DJ Lua"));
        repositorio().salvar(umaPessoa("DJ Sol"));

        assertThat(repositorio().buscarPorTrechoDoNome("LU"))
                .extracting(pessoa -> pessoa.nomeArtistico().valor())
                .containsExactly("DJ Lua");
    }

    @Test
    void buscarPorTrechoDeveOrdenarPeloNome() {
        repositorio().salvar(umaPessoa("Zeca"));
        repositorio().salvar(umaPessoa("Ana"));
        repositorio().salvar(umaPessoa("Lua"));

        assertThat(repositorio().buscarPorTrechoDoNome("a"))
                .extracting(pessoa -> pessoa.nomeArtistico().valor())
                .containsExactly("Ana", "Lua", "Zeca");
    }

    @Test
    void buscarPorTrechoSemResultadoDeveVoltarListaVazia() {
        repositorio().salvar(umaPessoa("DJ Lua"));

        assertThat(repositorio().buscarPorTrechoDoNome("xyz")).isEmpty();
    }
}
