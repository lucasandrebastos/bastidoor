package com.znsk.bastidoor.application.domain.model.pessoa;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public class Pessoa {
    private final PessoaId id;
    private NomeArtistico nomeArtistico;
    private String nomeReal;
    private Email email;
    private Set<Estilo> estilos;
    private Links links;
    private String telefone;

    private Pessoa(PessoaId id, NomeArtistico nomeArtistico, String nomeReal, Email email, Set<Estilo> estilos, Links links, String telefone){
        this.id = id;
        this.nomeArtistico = Objects.requireNonNull(nomeArtistico, "nome artístico");
        this.nomeReal = nomeReal;
        this.email = email;
        this.estilos = copiar(estilos);
        this.links = links == null ? Links.NENHUM : links;
        this.telefone = telefone;
    }


    public static Pessoa cadastrar(NomeArtistico nomeArtistico, String nomeReal, Email email, Set<Estilo> estilos, Links links, String telefone){
        return new Pessoa(null, nomeArtistico,  nomeReal,  email,  estilos,  links,  telefone);
    }

    public static Pessoa reconstituir(PessoaId id, NomeArtistico nomeArtistico, String nomeReal, Email email, Set<Estilo> estilos, Links links, String telefone){
        return new Pessoa(Objects.requireNonNull(id, "id"), nomeArtistico,  nomeReal,  email,  estilos,  links,  telefone);
    }


    // aqui que uma regra futura vai morar (por exemplo, guardar o nome antigo para as menções).
    public void renomear(NomeArtistico novoNome) {
        this.nomeArtistico = Objects.requireNonNull(novoNome, "nome artístico");
    }

    public void definirEstilos(Set<Estilo> novosEstilos) {
        this.estilos = copiar(novosEstilos);
    }

    public PessoaId id() { return id; }

    public NomeArtistico nomeArtistico() { return nomeArtistico; }
    public String nomeReal() { return nomeReal; }
    public Email email() { return email; }
    public String telefone() { return telefone; }
    public Links links() { return links; }

    public Set<Estilo> estilos() { return Set.copyOf(estilos); }

    private static Set<Estilo> copiar(Set<Estilo> origem) {
        return origem == null || origem.isEmpty()
                ? EnumSet.noneOf(Estilo.class)
                : EnumSet.copyOf(origem);
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) return true;
        if (!(outro instanceof Pessoa p)) return false; // pattern matching: testa e já converte
        return id != null && id.equals(p.id);
    }

    @Override
    public int hashCode() {
        // Constante para quem não tem id; assim o hash não muda depois do save.
        return id == null ? 0 : id.hashCode();
    }


}
