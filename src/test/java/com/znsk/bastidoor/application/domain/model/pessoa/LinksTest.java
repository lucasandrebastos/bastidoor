package com.znsk.bastidoor.application.domain.model.pessoa;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LinksTest {

    @Test
    void deveTransformarTextoEmBrancoEmNulo() {
        var links = new Links("", "   ", null, "\t\n");

        assertThat(links).isEqualTo(new Links(null, null, null, null));
        assertThat(links.spotify()).isNull();
    }

    @Test
    void deveTirarEspacosDasPontasDosLinks() {
        var links = new Links("  spotify", "   soundcloud  ", "insta gram ", "youtube");

        assertThat(links.spotify()).isEqualTo("spotify");
        assertThat(links.soundcloud()).isEqualTo("soundcloud");
        assertThat(links.instagram()).isEqualTo("insta gram");
        assertThat(links.youtube()).isEqualTo("youtube");
    }

    @Test
    void nenhumDeveTerTodosOsLinksNulos() {
        assertThat(Links.NENHUM.spotify()).isNull();
        assertThat(Links.NENHUM.soundcloud()).isNull();
        assertThat(Links.NENHUM.instagram()).isNull();
        assertThat(Links.NENHUM.youtube()).isNull();
    }
}
