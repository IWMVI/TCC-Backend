package br.edu.fateczl.tcc.strategy;

import br.edu.fateczl.tcc.domain.cliente.Cliente;
import br.edu.fateczl.tcc.domain.medida.Medida;
import br.edu.fateczl.tcc.enums.comum.SexoEnum;

public interface MedidaStrategy<T> {

    /**
     * Cria uma medida a partir do DTO apropriado
     * @param dto DTO específico (Feminina ou Masculina)
     * @param cliente Cliente associado
     * @return Entidade Medida
     */
    Medida criar(T dto, Cliente cliente);

    /**
     * Retorna o tipo de sexo que essa strategy atende
     */
    SexoEnum getTipo();
}