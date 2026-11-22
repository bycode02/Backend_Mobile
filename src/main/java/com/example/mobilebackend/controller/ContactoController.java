package com.example.mobilebackend.controller;

import com.example.mobilebackend.dto.ContactoDto;
import com.example.mobilebackend.service.ContactoService;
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
@RequestMapping("/api/contactos")
@RequiredArgsConstructor
public class ContactoController {

    private final ContactoService contactoService;

    /** GET /api/contactos (todos, con el nombre de su organización) o ?organizacionId=3. */
    @GetMapping
    public ResponseEntity<List<ContactoDto>> listar(@RequestParam(required = false) Long organizacionId) {
        return ResponseEntity.ok(contactoService.listar(organizacionId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactoDto> buscar(@PathVariable Long id) {
        return ResponseEntity.ok(contactoService.buscar(id));
    }

    @PostMapping
    public ResponseEntity<ContactoDto> crear(@Valid @RequestBody ContactoDto dto) {
        ContactoDto creado = contactoService.crear(dto);
        return ResponseEntity.created(URI.create("/api/contactos/" + creado.getId())).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContactoDto> actualizar(@PathVariable Long id, @Valid @RequestBody ContactoDto dto) {
        return ResponseEntity.ok(contactoService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        contactoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
