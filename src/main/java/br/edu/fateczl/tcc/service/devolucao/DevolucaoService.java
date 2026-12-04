package br.edu.fateczl.tcc.service.devolucao;

import br.edu.fateczl.tcc.domain.aluguel.Aluguel;
import br.edu.fateczl.tcc.domain.devolucao.Devolucao;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoRequest;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoResponse;
import br.edu.fateczl.tcc.dto.devolucao.DevolucaoUpdateRequest;
import br.edu.fateczl.tcc.exception.BusinessException;
import br.edu.fateczl.tcc.exception.ResourceNotFoundException;
import br.edu.fateczl.tcc.mapper.DevolucaoMapper;
import br.edu.fateczl.tcc.repository.DevolucaoRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class DevolucaoService {

    private final DevolucaoRepository devolucaoRepository;

    private static final String RESOURCE_DEVOLUCAO = "Devolucao";

    public DevolucaoService(DevolucaoRepository devolucaoRepository) {
        this.devolucaoRepository = devolucaoRepository;
    }


    // ===============================
    // CREATE
    // ===============================
    @Transactional
    public DevolucaoResponse criar(DevolucaoRequest dto, @NonNull Aluguel aluguel) {

        Objects.requireNonNull(aluguel, "aluguel must not be null");
        validarDevolucaoUnicaPorAluguel(aluguel);

        Devolucao devolucao = DevolucaoMapper.toEntity(dto, aluguel);

        devolucaoRepository.save(devolucao);
        return DevolucaoMapper.toResponse(devolucao);
    }


    // ===============================
    // UPDATE
    // ===============================
    @Transactional
    public DevolucaoResponse atualizar(@NonNull Long id, DevolucaoUpdateRequest dto) {

        Devolucao devolucao = buscarDevolucaoOuFalhar(id);

        DevolucaoMapper.updateEntity(devolucao, dto);

        devolucaoRepository.save(devolucao);
        return DevolucaoMapper.toResponse(devolucao);
    }


    // ===============================
    // READ - por ID
    // ===============================
    @Transactional(readOnly = true)
    public DevolucaoResponse buscarPorId(Long id) {
        return DevolucaoMapper.toResponse(buscarDevolucaoOuFalhar(id));
    }


    // ===============================
    // READ - todos
    // ===============================
    @Transactional(readOnly = true)
    public List<DevolucaoResponse> listarTodos() {
        return devolucaoRepository.findAll().stream()
                .map(DevolucaoMapper::toResponse)
                .toList();
    }


    // ===============================
    // DELETE
    // ===============================
    @Transactional
    public void deletar(@NonNull Long id) {
        Devolucao devolucao = buscarDevolucaoOuFalhar(id);
        devolucaoRepository.delete(devolucao);
    }


    // ===============================
    // HELPERS
    // ===============================
    @NonNull
    private Devolucao buscarDevolucaoOuFalhar(@NonNull Long id) {
        return devolucaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_DEVOLUCAO, id));
    }

    private void validarDevolucaoUnicaPorAluguel(Aluguel aluguel) {
        if (devolucaoRepository.existsByAluguelId(aluguel.getId())) {
            throw new BusinessException("Já existe devolução para este aluguel");
        }
    }
}