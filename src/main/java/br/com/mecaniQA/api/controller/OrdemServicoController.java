package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.dto.*;
import br.com.mecaniQA.api.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ordens-servico")
public class OrdemServicoController {
    private final OrdemServicoService service;

    public OrdemServicoController(OrdemServicoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrdemServicoResponseDTO> criar(@Valid @RequestBody OrdemServicoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<OrdemServicoResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{codigoOS}")
    public ResponseEntity<OrdemServicoResponseDTO> buscarPorId(@PathVariable("codigoOS") long codigoOS) {
        return ResponseEntity.ok(service.buscarPorId(codigoOS));
    }

    @PatchMapping("/{codigoOS}/status")
    public ResponseEntity<OrdemServicoResponseDTO> atualizarStatus(@PathVariable("codigoOS") long codigoOS,
            @Valid @RequestBody AtualizarStatusOSDTO dto) {
        return ResponseEntity.ok(service.atualizarStatus(codigoOS, dto.getStatus()));
    }

    @DeleteMapping("/{codigoOS}")
    public ResponseEntity<Void> deletar(@PathVariable("codigoOS") long codigoOS) {
        service.deletar(codigoOS);
        return ResponseEntity.noContent().build();
    }
}
