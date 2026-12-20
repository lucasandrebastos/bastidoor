package com.znsk.bastidoor.application.domain.model.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PessoaTest {


    private static Pessoa umaPessoa() {
        return Pessoa.cadastrar(new NomeArtistico("DJ Lua"), "Luana da Silva", null, Set.of(Estilo.HOUSE), Links.NENHUM, null);
    }

    @Nested
    class Cadastro {

        @Test
        void deveNascerSemId() {

            assertThat(umaPessoa().id()).isNull();
        }

        @Test
        void deveRecusarCadastroSemNomeArtistico() {

            assertThatThrownBy(() -> Pessoa.cadastrar(new NomeArtistico(null), "Luana", null, Set.of(Estilo.HOUSE), Links.NENHUM, null)).isInstanceOf(DadoInvalidoException.class).hasMessageContaining("O nome artístico da pessoa é obrigatório");
        }

        @Test
        void deveUsarLinksVaziosQuandoNaoVieremLinks() {
            var pessoa = Pessoa.cadastrar(new NomeArtistico("DJ Lua"), null, null, Set.of(Estilo.HOUSE), null, null);

            assertThat(pessoa.links()).isEqualTo(null);


        }
    }

    @Nested
    class Reconstituicao {

        @Test
        void deveExigirId() {
            assertThatThrownBy(() -> Pessoa.reconstituir(null, new NomeArtistico("DJ Lua"), null, null, null, null, null)).isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    class Comportamento {

        @Test
        void deveRenomear() {
            var pessoa = umaPessoa();

            pessoa.renomear(new NomeArtistico("Lua Nova"));

            assertThat(pessoa.nomeArtistico().valor()).isEqualTo("Lua Nova");
        }

        @Test
        void naoDeveMudarQuandoOConjuntoOriginalMudar() {
            var estilos = new HashSet<>(Set.of(Estilo.TECHNO));
            var pessoa = umaPessoa();
            pessoa.definirEstilos(estilos);


            estilos.add(Estilo.DISCO);


            assertThat(pessoa.estilos()).containsExactly(Estilo.TECHNO);
        }

        @Test
        void naoDevePermitirAlterarOsEstilosDeFora() {
            var pessoa = umaPessoa();


            assertThatThrownBy(() -> pessoa.estilos().add(Estilo.DISCO)).isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    class Identidade {

        @Test
        void pessoasComOMesmoIdSaoIguaisMesmoComDadosDiferentes() {
            var antes = Pessoa.reconstituir(new PessoaId(42), new NomeArtistico("DJ Lua"), null, null, null, null, null);
            var depois = Pessoa.reconstituir(new PessoaId(42), new NomeArtistico("Lua Nova"), null, null, EnumSet.of(Estilo.DISCO), null, null);


            assertThat(antes).isEqualTo(depois);

            assertThat(antes).hasSameHashCodeAs(depois);
        }

        @Test
        void duasPessoasSemIdNuncaSaoIguais() {

            assertThat(umaPessoa()).isNotEqualTo(umaPessoa());
        }
    }
}