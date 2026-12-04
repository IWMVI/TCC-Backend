package br.edu.fateczl.tcc.service.aluguel;

import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.aluguel.ItemAluguel;
import br.edu.fateczl.tcc.domain.traje.Traje;
import br.edu.fateczl.tcc.dto.aluguel.ItemAluguelRequest;
import br.edu.fateczl.tcc.enums.traje.StatusTraje;
import br.edu.fateczl.tcc.exception.BusinessException;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.mapper.ItemAluguelMapper;
import br.edu.fateczl.tcc.repository.ItemAluguelRepository;
import br.edu.fateczl.tcc.repository.TrajeRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class DisponibilidadeAluguel {
    private final TrajeRepository trajeRepository;
    private final ItemAluguelRepository itemAluguelRepository;

    public DisponibilidadeAluguel(TrajeRepository trajeRepository, ItemAluguelRepository itemAluguelRepository) {
        this.trajeRepository = trajeRepository;
        this.itemAluguelRepository = itemAluguelRepository;
    }

    public void validarDatas(LocalDate retirada, LocalDate devolucao) {
        if (devolucao.isBefore(retirada)) {
            throw new BusinessException("A data de devolução deve ser após a data de retirada");
        }

        if (retirada.isBefore(LocalDate.now())) {
            throw new BusinessException("A data de retirada não pode ser no passado");
        }
    }

    public void validarPeriodo(Long trajeId, LocalDate retirada, LocalDate devolucao, Long aluguelId) {
        if (itemAluguelRepository.trajeIndisponivelNoPeriodo(trajeId, retirada, devolucao, aluguelId)) {
            throw new BusinessException("Traje já está alugado nesse período");
        }
    }

    public List<ItemAluguel> criarItens(List<ItemAluguelRequest> itens, Aluguel aluguel, Long aluguelIdParaIgnorar) {
        List<ItemAluguel> resultado = new ArrayList<>();
        for (ItemAluguelRequest dto : itens) {
            Traje traje = trajeRepository.findById(dto.trajeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Traje", dto.trajeId()));
            if (traje.getStatus() == StatusTraje.MANUTENCAO || traje.getStatus() == StatusTraje.BLOQUEADO) {
                throw new BusinessException("Traje não está disponível");
            }
            validarPeriodo(dto.trajeId(), aluguel.getDataRetirada(), aluguel.getDataDevolucao(), aluguelIdParaIgnorar);
            resultado.add(ItemAluguelMapper.toEntity(traje, aluguel));
        }
        return Collections.unmodifiableList(resultado);
    }
}