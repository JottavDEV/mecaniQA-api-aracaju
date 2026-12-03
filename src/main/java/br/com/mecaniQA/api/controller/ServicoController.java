package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.dto.*;
import br.com.mecaniQA.api.service.ServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/servicos")
public class ServicoController {
    private final ServicoService service;

    public ServicoController(ServicoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ServicoResponseDTO> criar(@Valid @RequestBody ServicoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @GetMapping
    public ResponseEntity<List<ServicoResponseDTO>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/{codigoServico}")
    public ResponseEntity<ServicoResponseDTO> buscarPorId(@PathVariable("codigoServico") long codigoServico) {
        return ResponseEntity.ok(service.buscarPorId(codigoServico));
    }

    @PutMapping("/{codigoServico}")
    public ResponseEntity<ServicoResponseDTO> atualizar(@PathVariable("codigoServico") long codigoServico,
            @Valid @RequestBody ServicoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(codigoServico, dto));
    }

    @DeleteMapping("/{codigoServico}")
    public ResponseEntity<Void> deletar(@PathVariable("codigoServico") long codigoServico) {
        service.deletar(codigoServico);
        return ResponseEntity.noContent().build();
    }
}
