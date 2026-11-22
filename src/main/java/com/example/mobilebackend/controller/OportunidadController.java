package com.example.mobilebackend.controller;

import com.example.mobilebackend.dto.OportunidadDto;
import com.example.mobilebackend.dto.OportunidadFiltro;
import com.example.mobilebackend.service.OportunidadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/** Las mismas rutas que ya usa OportunidadApi en la app. */
@RestController
@RequestMapping("/api/oportunidades")
@RequiredArgsConstructor
public class OportunidadController {

    /** Usuario de la sesión que hace el cambio (para el historial). En Retrofit: @Header("X-Usuario-Id"). */
    public static final String HEADER_USUARIO = "X-Usuario-Id";

    private final OportunidadService oportunidadService;

    /**
     * GET /api/oportunidades?texto=&estado=&tipo=&prioridad=&responsableId=&organizacionId=
     * &comuna=&region=&desde=&hasta= (todos opcionales). Spring llena OportunidadFiltro con ellos.
     */
    @GetMapping
    public ResponseEntity<List<OportunidadDto>> listar(OportunidadFiltro filtro) {
        return ResponseEntity.ok(oportunidadService.listar(filtro));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OportunidadDto> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(oportunidadService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<OportunidadDto> crear(@Valid @RequestBody OportunidadDto dto) {
        OportunidadDto creada = oportunidadService.crear(dto);
        return ResponseEntity.created(URI.create("/api/oportunidades/" + creada.getId())).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OportunidadDto> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody OportunidadDto dto,
                                                     @RequestHeader(value = HEADER_USUARIO, required = false) Long usuarioId) {
        return ResponseEntity.ok(oportunidadService.actualizar(id, dto, usuarioId));
    }

    /** 204; su historial se elimina con ella. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        oportunidadService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
