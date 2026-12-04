package br.edu.fateczl.tcc.enums.traje;

import br.edu.fateczl.tcc.enums.DisplayEnum;
import br.edu.fateczl.tcc.enums.EnumUtils;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum StatusTraje implements DisplayEnum {
    DISPONIVEL("Disponível"),
    ALUGADO("Alugado"),
    MANUTENCAO("Manutenção"),
    BLOQUEADO("Bloqueado");

    private final String nomeExibicao;

    StatusTraje(String nomeExibicao) {
        this.nomeExibicao = nomeExibicao;
    }

    @Override
    @JsonValue
    public String getNomeExibicao() {
        return nomeExibicao;
    }

    @JsonCreator
    public static StatusTraje fromValue(String value) {
        return EnumUtils.fromValue(StatusTraje.class, value);
    }
}
