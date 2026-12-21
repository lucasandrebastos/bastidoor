package com.znsk.bastidoor.application.port.out.pessoa;

import com.znsk.bastidoor.application.domain.model.pessoa.Pessoa;
import com.znsk.bastidoor.application.domain.model.pessoa.PessoaId;

import java.util.List;
import java.util.Optional;

/**
 * O que o núcleo precisa de quem guarda pessoas. O comportamento esperado de toda implementação
 * está no PessoaRepositoryContrato, nos testes.
 */
public interface PessoaRepository {

    /** Devolve a pessoa salva. Se ela ainda não tinha id, a devolvida tem. */
    Pessoa salvar(Pessoa pessoa);

    Optional<Pessoa> buscarPorId(PessoaId id);

    /** Ignora maiúsculas e minúsculas, e ordena pelo nome artístico. */
    List<Pessoa> buscarPorTrechoDoNome(String trecho);
}
