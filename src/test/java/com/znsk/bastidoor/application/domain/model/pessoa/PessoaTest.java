package com.znsk.bastidoor.application.domain.model.pessoa;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PessoaTest {

    private static final NomeArtistico DJ_LUA = new NomeArtistico("DJ Lua");

    private static Pessoa umaPessoa() {
        return Pessoa.cadastrar(DJ_LUA, "Luana da Silva", null, Set.of(Estilo.HOUSE), Links.NENHUM, null);
    }

    private static Pessoa umaPessoaComId(long id) {
        return Pessoa.reconstituir(new PessoaId(id), DJ_LUA, null, null, Set.of(Estilo.HOUSE), Links.NENHUM, null);
    }

    @Nested
    class Cadastro {

        @Test
        void deveNascerSemId() {
            assertThat(umaPessoa().id()).isNull();
        }

        @Test
        void deveGuardarOsDadosInformados() {
            var links = new Links("spotify", null, "instagram", null);
            var email = new Email("lua@coletivo.com");

            var pessoa = Pessoa.cadastrar(DJ_LUA, "Luana da Silva", email, Set.of(Estilo.HOUSE, Estilo.DISCO), links, "11 99999-0000");

            assertThat(pessoa.nomeArtistico()).isEqualTo(DJ_LUA);
            assertThat(pessoa.nomeReal()).isEqualTo("Luana da Silva");
            assertThat(pessoa.email()).isEqualTo(email);
            assertThat(pessoa.telefone()).isEqualTo("11 99999-0000");
            assertThat(pessoa.estilos()).containsExactlyInAnyOrder(Estilo.HOUSE, Estilo.DISCO);
            assertThat(pessoa.links()).isEqualTo(links);
        }

        @Test
        void deveRecusarCadastroSemNomeArtistico() {
            // Nome em branco já é recusado no NomeArtisticoTest. Aqui falta o nome inteiro.
            assertThatThrownBy(() -> Pessoa.cadastrar(null, "Luana", null, Set.of(Estilo.HOUSE), Links.NENHUM, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("nome artístico");
        }

        @Test
        void deveUsarLinksVaziosQuandoNaoVieremLinks() {
            var pessoa = Pessoa.cadastrar(DJ_LUA, null, null, Set.of(Estilo.HOUSE), null, null);

            assertThat(pessoa.links()).isEqualTo(Links.NENHUM);
        }

        @Test
        void deveFicarSemEstilosQuandoNaoVieremEstilos() {
            var pessoa = Pessoa.cadastrar(DJ_LUA, null, null, null, Links.NENHUM, null);

            assertThat(pessoa.estilos()).isEmpty();
        }

        @Test
        void naoDeveMudarQuandoOConjuntoDoCadastroMudar() {
            var estilos = new HashSet<>(Set.of(Estilo.TECHNO));
            var pessoa = Pessoa.cadastrar(DJ_LUA, null, null, estilos, Links.NENHUM, null);

            estilos.add(Estilo.DISCO);

            assertThat(pessoa.estilos()).containsExactly(Estilo.TECHNO);
        }
    }

    @Nested
    class Reconstituicao {

        @Test
        void deveExigirId() {
            assertThatThrownBy(() -> Pessoa.reconstituir(null, DJ_LUA, null, null, Set.of(), Links.NENHUM, null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("id");
        }

        @Test
        void deveGuardarOId() {
            assertThat(umaPessoaComId(42).id()).isEqualTo(new PessoaId(42));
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
        void deveRecusarRenomearParaNulo() {
            var pessoa = umaPessoa();

            assertThatThrownBy(() -> pessoa.renomear(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("nome artístico");
            assertThat(pessoa.nomeArtistico()).isEqualTo(DJ_LUA);
        }

        @Test
        void deveTrocarOsEstilos() {
            var pessoa = umaPessoa();

            pessoa.definirEstilos(Set.of(Estilo.TECHNO, Estilo.DISCO));

            assertThat(pessoa.estilos()).containsExactlyInAnyOrder(Estilo.TECHNO, Estilo.DISCO);
        }

        @Test
        void deveFicarSemEstilosAoDefinirNulo() {
            var pessoa = umaPessoa();

            pessoa.definirEstilos(null);

            assertThat(pessoa.estilos()).isEmpty();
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

            assertThatThrownBy(() -> pessoa.estilos().add(Estilo.DISCO))
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    class Identidade {

        @Test
        void pessoasComOMesmoIdSaoIguaisMesmoComDadosDiferentes() {
            var antes = umaPessoaComId(42);
            var depois = Pessoa.reconstituir(new PessoaId(42), new NomeArtistico("Lua Nova"), null, null, EnumSet.of(Estilo.DISCO), Links.NENHUM, null);

            assertThat(antes).isEqualTo(depois);
            assertThat(antes).hasSameHashCodeAs(depois);
        }

        @Test
        void pessoasComIdsDiferentesSaoDiferentes() {
            assertThat(umaPessoaComId(1)).isNotEqualTo(umaPessoaComId(2));
        }

        @Test
        void duasPessoasSemIdNuncaSaoIguais() {
            assertThat(umaPessoa()).isNotEqualTo(umaPessoa());
        }
    }
}
