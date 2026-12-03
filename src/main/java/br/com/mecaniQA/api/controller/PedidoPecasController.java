package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.dto.*;
import br.com.mecaniQA.api.service.PedidoPecasService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos-pecas")
public class PedidoPecasController {
    private final PedidoPecasService service;

    public PedidoPecasController(PedidoPecasService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PedidoPecasResponseDTO> criar(@Valid @RequestBody PedidoPecasRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<PedidoPecasResponseDTO>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{codigoPedido}")
    public ResponseEntity<PedidoPecasResponseDTO> buscarPorId(@PathVariable("codigoPedido") long codigoPedido) {
        return ResponseEntity.ok(service.buscarPorId(codigoPedido));
    }

    @PostMapping("/{codigoPedido}/itens")
    public ResponseEntity<PedidoPecasResponseDTO> adicionarItem(@PathVariable("codigoPedido") long codigoPedido,
            @Valid @RequestBody ItemPedidoRequestDTO dto) {
        return ResponseEntity.ok(service.adicionarItem(codigoPedido, dto));
    }

    @PatchMapping("/{codigoPedido}/status")
    public ResponseEntity<PedidoPecasResponseDTO> atualizarStatus(@PathVariable("codigoPedido") long codigoPedido,
            @Valid @RequestBody AtualizarStatusPedidoDTO dto) {
        return ResponseEntity.ok(service.atualizarStatus(codigoPedido, dto.getStatus()));
    }

    @DeleteMapping("/{codigoPedido}")
    public ResponseEntity<Void> deletar(@PathVariable("codigoPedido") long codigoPedido) {
        service.deletar(codigoPedido);
        return ResponseEntity.noContent().build();
    }
}
