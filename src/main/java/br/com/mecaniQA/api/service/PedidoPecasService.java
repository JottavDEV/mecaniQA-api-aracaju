package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.ItemPedidoRequestDTO;
import br.com.mecaniQA.api.dto.PedidoPecasRequestDTO;
import br.com.mecaniQA.api.enums.StatusPedido;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.PecaNaoEncontradaException;
import br.com.mecaniQA.api.exception.PedidoPecasNaoEncontradoException;
import br.com.mecaniQA.api.model.ItemPedido;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.PedidoPecas;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import br.com.mecaniQA.api.dto.PedidoPecasResponseDTO;
import br.com.mecaniQA.api.mapper.PedidoPecasMapper;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PedidoPecasService {

    private final PedidoPecasRepository repository;
    private final PedidoPecasMapper mapper;
    private final PecaRepository pecaRepository;

    public PedidoPecasService(PedidoPecasRepository repository, PecaRepository pecaRepository, PedidoPecasMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
        this.pecaRepository = pecaRepository;
    }

    // ===================== CREATE (US03) =====================
    @Transactional
    public PedidoPecasResponseDTO criar(PedidoPecasRequestDTO dto) {
        if (dto == null || dto.getItens() == null || dto.getItens().isEmpty()) {
            throw new DadosInvalidosException("O pedido precisa ter ao menos um item");
        }

        PedidoPecas pedido = new PedidoPecas();
        for (ItemPedidoRequestDTO itemDTO : dto.getItens()) {
            pedido.adicionarItem(montarItem(itemDTO));
        }

        return mapper.paraResponseDTO(repository.saveAndFlush(pedido));
    }

    // ===================== READ =====================
    public List<PedidoPecasResponseDTO> listarTodos() {
        return repository.findAllByOrderByCodigoPedidoAsc().stream()
                .map(mapper::paraResponseDTO).toList();
    }

    public PedidoPecasResponseDTO buscarPorId(long codigoPedido) {
        return mapper.paraResponseDTO(buscarEntidade(codigoPedido));
    }

    private PedidoPecas buscarEntidade(long codigoPedido) {
        return repository.findById(codigoPedido)
                .orElseThrow(() -> new PedidoPecasNaoEncontradoException(codigoPedido));
    }

    // ===================== UPDATE - ADICIONAR ITEM (US04) =====================
    @Transactional
    public PedidoPecasResponseDTO adicionarItem(long codigoPedido, ItemPedidoRequestDTO dto) {
        PedidoPecas pedido = buscarEntidade(codigoPedido);
        pedido.adicionarItem(montarItem(dto));
        pedido.setDataAtualizacao(LocalDateTime.now());
        return mapper.paraResponseDTO(repository.saveAndFlush(pedido));
    }

    // ===================== UPDATE - STATUS (US05) =====================
    @Transactional
    public PedidoPecasResponseDTO atualizarStatus(long codigoPedido, StatusPedido novoStatus) {
        if (novoStatus == null) {
            throw new DadosInvalidosException("O novo status é obrigatório");
        }
        PedidoPecas pedido = buscarEntidade(codigoPedido);
        pedido.setStatus(novoStatus);
        pedido.setDataAtualizacao(LocalDateTime.now());
        return mapper.paraResponseDTO(repository.saveAndFlush(pedido));
    }

    // ===================== DELETE =====================
    @Transactional
    public void deletar(long codigoPedido) {
        if (!repository.existsById(codigoPedido)) {
            throw new PedidoPecasNaoEncontradoException(codigoPedido);
        }
        repository.deleteById(codigoPedido);
        repository.flush();
    }

    // ===================== AUXILIAR =====================
    private ItemPedido montarItem(ItemPedidoRequestDTO dto) {
        if (dto == null || dto.getCodigoSKU() == null) {
            throw new DadosInvalidosException("O código SKU da peça é obrigatório");
        }
        if (dto.getQuantidade() <= 0) {
            throw new DadosInvalidosException("A quantidade deve ser maior que zero");
        }
        Long codigoSKU = dto.getCodigoSKU();
        Peca peca = pecaRepository.findById(codigoSKU)
                .orElseThrow(() -> new DadosInvalidosException(new PecaNaoEncontradaException(codigoSKU).getMessage()));
        return new ItemPedido(peca, dto.getQuantidade());
    }
}
