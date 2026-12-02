package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.dto.*;
import br.com.mecaniQA.api.service.PecaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/pecas")
public class PecaController {
    private final PecaService service;

    public PecaController(PecaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<PecaResponseDTO> salvar(@Valid @RequestBody PecaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @GetMapping
    public ResponseEntity<List<PecaResponseDTO>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @GetMapping("/{codigoSKU}")
    public ResponseEntity<PecaResponseDTO> buscarPorId(@PathVariable("codigoSKU") long codigoSKU) {
        return ResponseEntity.ok(service.buscarPorId(codigoSKU));
    }

    @PutMapping("/{codigoSKU}")
    public ResponseEntity<PecaResponseDTO> atualizar(@PathVariable("codigoSKU") long codigoSKU,
            @Valid @RequestBody PecaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(codigoSKU, dto));
    }

    @DeleteMapping("/{codigoSKU}")
    public ResponseEntity<Void> deletar(@PathVariable("codigoSKU") long codigoSKU) {
        service.deletar(codigoSKU);
        return ResponseEntity.noContent().build();
    }
}
