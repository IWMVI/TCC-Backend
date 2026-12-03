package br.edu.fateczl.tcc.service.aluguel;

import br.edu.fateczl.tcc.domain.aluguel.ItemAluguel;
import br.edu.fateczl.tcc.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CalculadoraValorAluguel {
    public BigDecimal calcular(List<ItemAluguel> itens, BigDecimal desconto) {
        BigDecimal total = BigDecimal.ZERO;

        for (ItemAluguel item : itens) {
            total = total.add(item.getTraje().getValorItem());
        }

        BigDecimal valorComDesconto = total.subtract(desconto != null ? desconto : BigDecimal.ZERO);

        if (valorComDesconto.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("O valor com desconto não pode ser negativo");
        }

        return valorComDesconto;
    }
}