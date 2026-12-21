package com.znsk.bastidoor.application.port.in.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Email;
import com.znsk.bastidoor.application.domain.model.pessoa.Estilo;
import com.znsk.bastidoor.application.domain.model.pessoa.Links;
import com.znsk.bastidoor.application.domain.model.pessoa.NomeArtistico;

import java.util.Objects;
import java.util.Set;

/**
 * Os dados para cadastrar uma pessoa. Só o nome artístico é obrigatório.
 *
 * <p>Usa os value objects do modelo, e não String: se o comando existe, o formato já é válido.
 */
public record CadastrarPessoaCommand(
        NomeArtistico nomeArtistico,
        String nomeReal,
        Email email,
        Set<Estilo> estilos,
        Links links,
        String telefone) {

    public CadastrarPessoaCommand {
        Objects.requireNonNull(nomeArtistico, "nome artístico");
    }
}
