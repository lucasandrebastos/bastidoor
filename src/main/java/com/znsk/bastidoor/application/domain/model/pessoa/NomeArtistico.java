package com.znsk.bastidoor.application.domain.model.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;

public record NomeArtistico(String valor) {
    public NomeArtistico {
        if(valor == null || valor.isBlank()){
            throw new DadoInvalidoException("O nome artístico da pessoa é obrigatório");
        }
        if(valor.length() >= 100){
            throw new DadoInvalidoException("O nome artístico não pode ultrapassar 100 caracteres");
        }
        valor = valor.strip();
    }
}
