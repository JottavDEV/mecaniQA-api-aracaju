package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.OrdemServicoRequestDTO;
import br.com.mecaniQA.api.enums.StatusOS;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.OrdemServicoNaoEncontradaException;
import br.com.mecaniQA.api.exception.ServicoNaoEncontradoException;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import br.com.mecaniQA.api.repository.ServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import br.com.mecaniQA.api.dto.OrdemServicoResponseDTO;
import br.com.mecaniQA.api.mapper.OrdemServicoMapper;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrdemServicoService {

    private final OrdemServicoRepository repository;
    private final OrdemServicoMapper mapper;
    private final ServicoRepository servicoRepository;

    public OrdemServicoService(OrdemServicoRepository repository, ServicoRepository servicoRepository, OrdemServicoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
        this.servicoRepository = servicoRepository;
    }

    // ===================== CREATE (US01) =====================
    @Transactional
    public OrdemServicoResponseDTO criar(OrdemServicoRequestDTO dto) {
        if (dto == null || dto.getCodigosServicos() == null || dto.getCodigosServicos().isEmpty()) {
            throw new DadosInvalidosException("A ordem de serviço precisa ter ao menos um serviço");
        }

        OrdemServico.Builder builder = OrdemServico.builder()
                .comCliente(dto.getClienteNome())
                .comVeiculo(dto.getVeiculo())
                .comDescricaoProblema(dto.getDescricaoProblema());

        for (Long codigoServico : dto.getCodigosServicos()) {
            if (codigoServico == null) {
                throw new DadosInvalidosException("O código de um dos serviços não foi informado");
            }
            Servico servico = servicoRepository.findById(codigoServico)
                    .orElseThrow(() -> new DadosInvalidosException(new ServicoNaoEncontradoException(codigoServico).getMessage()));
            builder.adicionarServico(servico);
        }

        return mapper.paraResponseDTO(repository.saveAndFlush(builder.build()));
    }

    // ===================== READ =====================
    public List<OrdemServicoResponseDTO> listarTodas() {
        return repository.findAllByOrderByCodigoOSAsc().stream()
                .map(mapper::paraResponseDTO).toList();
    }

    public OrdemServicoResponseDTO buscarPorId(long codigoOS) {
        return mapper.paraResponseDTO(buscarEntidade(codigoOS));
    }

    private OrdemServico buscarEntidade(long codigoOS) {
        return repository.findById(codigoOS)
                .orElseThrow(() -> new OrdemServicoNaoEncontradaException(codigoOS));
    }

    // ===================== UPDATE - STATUS (US02) =====================
    @Transactional
    public OrdemServicoResponseDTO atualizarStatus(long codigoOS, StatusOS novoStatus) {
        if (novoStatus == null) {
            throw new DadosInvalidosException("O novo status é obrigatório");
        }
        OrdemServico os = buscarEntidade(codigoOS);
        os.setStatus(novoStatus);
        os.setDataAtualizacao(LocalDateTime.now());
        return mapper.paraResponseDTO(repository.saveAndFlush(os));
    }

    // ===================== DELETE =====================
    @Transactional
    public void deletar(long codigoOS) {
        if (!repository.existsById(codigoOS)) {
            throw new OrdemServicoNaoEncontradaException(codigoOS);
        }
        repository.deleteById(codigoOS);
        repository.flush();
    }
}
