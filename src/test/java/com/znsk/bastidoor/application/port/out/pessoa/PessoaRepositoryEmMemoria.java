package com.znsk.bastidoor.application.port.out.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Fake de PessoaRepository para testar os serviços sem banco. */
public class PessoaRepositoryEmMemoria implements PessoaRepository {

    private final Map<PessoaId, Pessoa> pessoas = new HashMap<>();
    private long proximoId = 1;

    @Override
    public Pessoa salvar(Pessoa pessoa) {
        var id = pessoa.id() == null ? new PessoaId(proximoId++) : pessoa.id();
        pessoas.put(id, copiar(id, pessoa));
        return copiar(id, pessoa);
    }

    @Override
    public Optional<Pessoa> buscarPorId(PessoaId id) {
        return Optional.ofNullable(pessoas.get(id)).map(pessoa -> copiar(id, pessoa));
    }

    @Override
    public List<Pessoa> buscarPorTrechoDoNome(String trecho) {
        return pessoas.values().stream()
                .filter(pessoa -> nome(pessoa).contains(trecho.toLowerCase()))
                .sorted(Comparator.comparing(PessoaRepositoryEmMemoria::nome))
                .map(pessoa -> copiar(pessoa.id(), pessoa))
                .toList();
    }

    private static String nome(Pessoa pessoa) {
        return pessoa.nomeArtistico().valor().toLowerCase();
    }

    // Guarda e devolve cópias, como um banco: mudar o objeto sem chamar salvar não muda o que está guardado.
    private static Pessoa copiar(PessoaId id, Pessoa pessoa) {
        return Pessoa.reconstituir(id, pessoa.nomeArtistico(), pessoa.nomeReal(), pessoa.email(),
                pessoa.estilos(), pessoa.links(), pessoa.telefone());
    }
}
