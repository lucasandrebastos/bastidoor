package com.znsk.bastidoor.application.port.out.pessoa;

/** Roda todos os testes do contrato contra o fake. O JUnit cria uma instância nova, vazia, por teste. */
class PessoaRepositoryEmMemoriaTest extends PessoaRepositoryContrato {

    private final PessoaRepository repositorio = new PessoaRepositoryEmMemoria();

    @Override
    protected PessoaRepository repositorio() {
        return repositorio;
    }
}
