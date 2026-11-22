package com.example.mobilebackend.controller;

import com.example.mobilebackend.dto.SeguimientoDto;
import com.example.mobilebackend.service.SeguimientoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** El historial cuelga de su oportunidad: /api/oportunidades/{oportunidadId}/seguimientos. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SeguimientoController {

    private final SeguimientoService seguimientoService;

    /** Todos los seguimientos: la app los usa para sincronizar su copia local. */
    @GetMapping("/seguimientos")
    public ResponseEntity<List<SeguimientoDto>> todos() {
        return ResponseEntity.ok(seguimientoService.todos());
    }

    /** Historial de una oportunidad, lo más reciente primero. */
    @GetMapping("/oportunidades/{oportunidadId}/seguimientos")
    public ResponseEntity<List<SeguimientoDto>> historial(@PathVariable Long oportunidadId) {
        return ResponseEntity.ok(seguimientoService.historial(oportunidadId));
    }

    /** 201 con la acción registrada. Si trae nuevoEstado, también cambia el estado de la oportunidad. */
    @PostMapping("/oportunidades/{oportunidadId}/seguimientos")
    public ResponseEntity<SeguimientoDto> registrar(@PathVariable Long oportunidadId,
                                                    @Valid @RequestBody SeguimientoDto dto) {
        SeguimientoDto creado = seguimientoService.registrar(oportunidadId, dto);
        return ResponseEntity.status(201).body(creado);
    }
}
