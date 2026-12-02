package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.ServicoRequestDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.ServicoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.ServicoMapper;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.repository.ServicoRepository;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import br.com.mecaniQA.api.dto.ServicoResponseDTO;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ServicoService {

    private final ServicoRepository repository;
    private final ServicoMapper mapper;
    private final OrdemServicoRepository referencias;

    public ServicoService(ServicoRepository repository, ServicoMapper mapper, OrdemServicoRepository referencias) {
        this.repository = repository;
        this.mapper = mapper;
        this.referencias = referencias;
    }

    @Transactional
    public ServicoResponseDTO salvar(ServicoRequestDTO dto) {
        Servico servico = mapper.paraModel(validarDTO(dto));
        validar(servico);
        return mapper.paraResponseDTO(repository.saveAndFlush(servico));
    }

    public List<ServicoResponseDTO> listarTodos() {
        return repository.findAllByOrderByCodigoServicoAsc().stream()
                .map(mapper::paraResponseDTO).toList();
    }

    public ServicoResponseDTO buscarPorId(long codigoServico) {
        return mapper.paraResponseDTO(buscarEntidade(codigoServico));
    }

    private Servico buscarEntidade(long codigoServico) {
        return repository.findById(codigoServico)
                .orElseThrow(() -> new ServicoNaoEncontradoException(codigoServico));
    }

    @Transactional
    public ServicoResponseDTO atualizar(long codigoServico, ServicoRequestDTO dto) {
        Servico dados = mapper.paraModel(validarDTO(dto));
        validar(dados);
        Servico servico = buscarEntidade(codigoServico);

        servico.setNomeServico(dados.getNomeServico());
        servico.setDescricaoServico(dados.getDescricaoServico());
        servico.setTempoEstimadoMinutos(dados.getTempoEstimadoMinutos());
        servico.setCustoTabelado(dados.getCustoTabelado());

        servico.setDataAtualizacao(LocalDateTime.now());
        return mapper.paraResponseDTO(repository.saveAndFlush(servico));
    }

    @Transactional
    public void deletar(long codigoServico) {
        if (!repository.existsById(codigoServico)) {
            throw new ServicoNaoEncontradoException(codigoServico);
        }
        if (referencias.existsByServicos_CodigoServico(codigoServico)) {
            throw new DadosInvalidosException("O serviço " + codigoServico + " não pode ser removido porque está em uma ordem de serviço");
        }
        repository.deleteById(codigoServico);
        repository.flush();
    }

    // ===================== VALIDAÇÃO =====================
    private ServicoRequestDTO validarDTO(ServicoRequestDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException("Os dados do serviço são obrigatórios");
        }
        return dto;
    }

    private void validar(Servico servico) {
        if (servico == null) {
            throw new DadosInvalidosException("Os dados do serviço são obrigatórios");
        }
        if (servico.getNomeServico() == null || servico.getNomeServico().isBlank()) {
            throw new DadosInvalidosException("O nome do serviço é obrigatório");
        }
        if (servico.getDescricaoServico() == null || servico.getDescricaoServico().isBlank()) {
            throw new DadosInvalidosException("A descrição do serviço é obrigatória");
        }
    }
}
