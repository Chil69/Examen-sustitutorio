package com.examen.matricula.controller;

import com.examen.matricula.dto.DescuentoDTO;
import com.examen.matricula.service.DescuentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/descuentos")
public class DescuentoController {

    private final DescuentoService service;

    public DescuentoController(DescuentoService s) { this.service = s; }

    @GetMapping
    public ResponseEntity<List<DescuentoDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DescuentoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(service.obtener(id));
    }

    @PostMapping
    public ResponseEntity<DescuentoDTO> crear(@Valid @RequestBody DescuentoDTO dto) {
        DescuentoDTO d = service.crear(dto);
        return ResponseEntity.created(URI.create("/api/v1/descuentos/" + d.getId())).body(d);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DescuentoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody DescuentoDTO dto) {
        return ResponseEntity.ok(service.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
