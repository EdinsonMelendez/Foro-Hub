package com.forohub.controller;

import com.forohub.dto.TopicoCreateDTO;
import com.forohub.dto.TopicoDTO;
import com.forohub.service.TopicoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/topicos")
public class TopicoController {

    private final TopicoService topicoService;

    public TopicoController(TopicoService topicoService) {
        this.topicoService = topicoService;
    }

    @GetMapping
    public Page<TopicoDTO> listar(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pageable p = PageRequest.of(page, size, Sort.by("fechaCreacion").descending());
        return topicoService.listar(p);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TopicoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(topicoService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<TopicoDTO> crear(@Valid @RequestBody TopicoCreateDTO dto, @AuthenticationPrincipal UserDetails userDetails) {
        TopicoDTO creado = topicoService.crear(dto, userDetails.getUsername());
        return ResponseEntity.status(201).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TopicoDTO> actualizar(@PathVariable Long id, @Valid @RequestBody TopicoCreateDTO dto) {
        return ResponseEntity.ok(topicoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        topicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
