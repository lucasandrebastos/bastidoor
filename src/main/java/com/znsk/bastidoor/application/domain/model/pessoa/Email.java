package com.znsk.bastidoor.application.domain.model.pessoa;

import com.znsk.bastidoor.application.domain.model.exceptions.DadoInvalidoException;

import java.util.regex.Pattern;

public record Email (String valor) {

    private static final Pattern FORMATO = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    public Email{
        if (valor == null || !FORMATO.matcher(valor.strip()).matches()) {
            throw new DadoInvalidoException("e-mail inválido: " + valor);
        }
        valor = valor.strip().toLowerCase();
    }

}
