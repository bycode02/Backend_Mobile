package com.example.mobilebackend.controller;

import com.example.mobilebackend.dto.ContactoDto;
import com.example.mobilebackend.dto.EventoDto;
import com.example.mobilebackend.dto.OrganizacionDto;
import com.example.mobilebackend.service.ContactoService;
import com.example.mobilebackend.service.EventoService;
import com.example.mobilebackend.service.OrganizacionService;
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
@RequestMapping("/api/organizaciones")
@RequiredArgsConstructor
public class OrganizacionController {

    private final OrganizacionService organizacionService;
    private final ContactoService contactoService;
    private final EventoService eventoService;

    /** GET /api/organizaciones?texto=demo (busca en nombre, rubro y comuna). */
    @GetMapping
    public ResponseEntity<List<OrganizacionDto>> listar(@RequestParam(required = false) String texto) {
        return ResponseEntity.ok(organizacionService.listar(texto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizacionDto> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(organizacionService.buscar(id));
    }

    /** Sección CONTACTOS del detalle de la organización. */
    @GetMapping("/{id}/contactos")
    public ResponseEntity<List<ContactoDto>> contactos(@PathVariable Long id) {
        organizacionService.buscar(id); // 404 si no existe
        return ResponseEntity.ok(contactoService.listar(id));
    }

    /** Sección EVENTOS del detalle de la organización. */
    @GetMapping("/{id}/eventos")
    public ResponseEntity<List<EventoDto>> eventos(@PathVariable Long id) {
        organizacionService.buscar(id);
        return ResponseEntity.ok(eventoService.listar(null, id, null, null));
    }

    @PostMapping
    public ResponseEntity<OrganizacionDto> crear(@Valid @RequestBody OrganizacionDto dto) {
        OrganizacionDto creada = organizacionService.crear(dto);
        return ResponseEntity.created(URI.create("/api/organizaciones/" + creada.getId())).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganizacionDto> actualizar(@PathVariable Long id, @Valid @RequestBody OrganizacionDto dto) {
        return ResponseEntity.ok(organizacionService.actualizar(id, dto));
    }

    /** 204; 409 si tiene contactos o eventos. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        organizacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
