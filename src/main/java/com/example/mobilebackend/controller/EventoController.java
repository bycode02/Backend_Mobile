package com.example.mobilebackend.controller;

import com.example.mobilebackend.dto.EventoDto;
import com.example.mobilebackend.service.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService eventoService;

    /** GET /api/eventos?texto=&organizacionId=&desde=&hasta= (todos opcionales). */
    @GetMapping
    public ResponseEntity<List<EventoDto>> listar(@RequestParam(required = false) String texto,
                                                  @RequestParam(required = false) Long organizacionId,
                                                  @RequestParam(required = false) Long desde,
                                                  @RequestParam(required = false) Long hasta) {
        return ResponseEntity.ok(eventoService.listar(texto, organizacionId, desde, hasta));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventoDto> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(eventoService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<EventoDto> crear(@Valid @RequestBody EventoDto dto) {
        EventoDto creado = eventoService.crear(dto);
        return ResponseEntity.created(URI.create("/api/eventos/" + creado.getId())).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventoDto> actualizar(@PathVariable Long id, @Valid @RequestBody EventoDto dto) {
        return ResponseEntity.ok(eventoService.actualizar(id, dto));
    }

    /** 204; 409 si tiene oportunidades. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        eventoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
