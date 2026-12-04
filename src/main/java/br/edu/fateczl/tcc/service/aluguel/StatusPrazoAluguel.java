package br.edu.fateczl.tcc.service.aluguel;

import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.enums.aluguel.StatusAluguel;
import br.edu.fateczl.tcc.repository.AluguelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StatusPrazoAluguel {
    private final AluguelRepository aluguelRepository;

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    public void sincronizarTodos() {
        LocalDate hoje = LocalDate.now(FUSO);
        List<Aluguel> paraAtraso = aluguelRepository.findAlugueisAtrasados(StatusAluguel.ATIVO, hoje);
        for (Aluguel aluguel : paraAtraso) {
            aluguel.setStatus(StatusAluguel.ATRASO);
        }
        if (!paraAtraso.isEmpty()) {
            aluguelRepository.saveAll(paraAtraso);
        }
        List<Aluguel> paraReativar = aluguelRepository.findAlugueisComPrazoVigente(StatusAluguel.ATRASO, hoje);
        for (Aluguel aluguel : paraReativar) {
            aluguel.setStatus(StatusAluguel.ATIVO);
        }
        if (!paraReativar.isEmpty()) {
            aluguelRepository.saveAll(paraReativar);
        }
    }

    public void sincronizar(Aluguel aluguel) {
        if (aluguel.getStatus() == StatusAluguel.ATIVO || aluguel.getStatus() == StatusAluguel.ATRASO) {
            atualizar(aluguel, aluguel.getDataDevolucao());
        }
    }

    public void atualizar(Aluguel aluguel, LocalDate dataDevolucaoPrevista) {
        if (dataDevolucaoPrevista.isBefore(LocalDate.now(FUSO))) {
            aluguel.setStatus(StatusAluguel.ATRASO);
        } else if (aluguel.getStatus() == StatusAluguel.ATRASO) {
            aluguel.setStatus(StatusAluguel.ATIVO);
        }
    }
}