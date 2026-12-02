package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.PecaRequestDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.PecaNaoEncontradaException;
import br.com.mecaniQA.api.mapper.PecaMapper;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import br.com.mecaniQA.api.dto.PecaResponseDTO;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PecaService {

    private final PecaRepository repository;
    private final PecaMapper mapper;
    private final PedidoPecasRepository referencias;

    public PecaService(PecaRepository repository, PecaMapper mapper, PedidoPecasRepository referencias) {
        this.repository = repository;
        this.mapper = mapper;
        this.referencias = referencias;
    }

    @Transactional
    public PecaResponseDTO salvar(PecaRequestDTO dto) {
        Peca peca = mapper.paraModel(validarDTO(dto));
        validar(peca);
        return mapper.paraResponseDTO(repository.saveAndFlush(peca));
    }

    public List<PecaResponseDTO> listarTodas() {
        return repository.findAllByOrderByCodigoSKUAsc().stream()
                .map(mapper::paraResponseDTO).toList();
    }

    public PecaResponseDTO buscarPorId(long codigoSKU) {
        return mapper.paraResponseDTO(buscarEntidade(codigoSKU));
    }

    private Peca buscarEntidade(long codigoSKU) {
        return repository.findById(codigoSKU)
                .orElseThrow(() -> new PecaNaoEncontradaException(codigoSKU));
    }

    @Transactional
    public PecaResponseDTO atualizar(long codigoSKU, PecaRequestDTO dto) {
        Peca dados = mapper.paraModel(validarDTO(dto));
        validar(dados);
        Peca peca = buscarEntidade(codigoSKU);

        peca.setNome(dados.getNome());
        peca.setCodigobarras(dados.getCodigobarras());
        peca.setFornecedor(dados.getFornecedor());
        peca.setQuantidade(dados.getQuantidade());
        peca.setPrecoCusto(dados.getPrecoCusto());
        peca.setPrecoVenda(dados.getPrecoVenda());
        peca.setTamanho(dados.getTamanho());
        peca.setCor(dados.getCor());
        peca.setCategoriaPeca(dados.getCategoriaPeca());

        peca.setDataAtualizacao(LocalDateTime.now());
        return mapper.paraResponseDTO(repository.saveAndFlush(peca));
    }

    @Transactional
    public void deletar(long codigoSKU) {
        if (!repository.existsById(codigoSKU)) {
            throw new PecaNaoEncontradaException(codigoSKU);
        }
        if (referencias.existsByItens_Peca_CodigoSKU(codigoSKU)) {
            throw new DadosInvalidosException("A peça " + codigoSKU + " não pode ser removida porque está em um pedido");
        }
        repository.deleteById(codigoSKU);
        repository.flush();
    }

    // ===================== VALIDAÇÃO =====================
    private PecaRequestDTO validarDTO(PecaRequestDTO dto) {
        if (dto == null) {
            throw new DadosInvalidosException("Os dados da peça são obrigatórios");
        }
        return dto;
    }

    private void validar(Peca peca) {
        if (peca == null) {
            throw new DadosInvalidosException("Os dados da peça são obrigatórios");
        }
        if (peca.getNome() == null || peca.getNome().isBlank()) {
            throw new DadosInvalidosException("O nome da peça é obrigatório");
        }
        if (peca.getFornecedor() == null || peca.getFornecedor().isBlank()) {
            throw new DadosInvalidosException("O fornecedor é obrigatório");
        }
        if (peca.getCategoriaPeca() == null) {
            throw new DadosInvalidosException("A categoria da peça é obrigatória");
        }
    }
}
