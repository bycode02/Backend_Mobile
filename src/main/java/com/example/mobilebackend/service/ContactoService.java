package com.example.mobilebackend.service;

import com.example.mobilebackend.dto.ContactoDto;
import com.example.mobilebackend.dto.DtoPatterns;
import com.example.mobilebackend.exception.RecursoNoEncontradoException;
import com.example.mobilebackend.exception.ValidacionException;
import com.example.mobilebackend.model.Contacto;
import com.example.mobilebackend.model.Organizacion;
import com.example.mobilebackend.repository.ContactoRepository;
import com.example.mobilebackend.repository.OrganizacionRepository;
import com.example.mobilebackend.util.Catalogos;
import com.example.mobilebackend.util.Texto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactoService {

    private static final Pattern EMAIL = Pattern.compile(DtoPatterns.EMAIL);
    private static final Pattern TELEFONO = Pattern.compile("^\\+?[0-9 ]+$");

    private final ContactoRepository contactoRepository;
    private final OrganizacionRepository organizacionRepository;

    /** organizacionId null = todos los contactos. */
    public List<ContactoDto> listar(Long organizacionId) {
        return contactoRepository.buscar(organizacionId).stream().map(this::toDto).toList();
    }

    public ContactoDto buscar(Long id) {
        return toDto(obtener(id));
    }

    @Transactional
    public ContactoDto crear(ContactoDto dto) {
        Organizacion organizacion = validar(dto);
        Contacto contacto = new Contacto();
        toEntity(dto, contacto, organizacion);
        return toDto(contactoRepository.save(contacto));
    }

    @Transactional
    public ContactoDto actualizar(Long id, ContactoDto dto) {
        Contacto contacto = obtener(id);
        Organizacion organizacion = validar(dto);
        toEntity(dto, contacto, organizacion);
        return toDto(contactoRepository.save(contacto));
    }

    /** Los seguimientos con este contacto quedan sin contacto (ON DELETE SET NULL). */
    @Transactional
    public void eliminar(Long id) {
        contactoRepository.delete(obtener(id));
    }

    private Contacto obtener(Long id) {
        return contactoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el contacto " + id));
    }

    /** Reglas de ContactoValidator; devuelve la organización ya buscada. */
    private Organizacion validar(ContactoDto dto) {
        Map<String, String> errores = new LinkedHashMap<>();
        Organizacion organizacion = organizacionRepository.findById(dto.getOrganizacionId()).orElse(null);
        if (organizacion == null) {
            errores.put("organizacionId", "La organización seleccionada no existe");
        }
        if (!Catalogos.AREAS_CONTACTO.contains(dto.getArea())) {
            errores.put("area", "Selecciona un área válida");
        }
        if (!Catalogos.MEDIOS_CONTACTO.contains(dto.getMedioPreferente())) {
            errores.put("medioPreferente", "Selecciona un medio válido");
        }
        if (!Catalogos.ESTADOS_CONTACTO.contains(dto.getEstado())) {
            errores.put("estado", "Selecciona un estado válido");
        }
        // Correo y teléfono son opcionales: solo se revisa el formato si se escribieron.
        String correo = Texto.limpio(dto.getCorreo());
        if (!correo.isEmpty() && !EMAIL.matcher(correo).matches()) {
            errores.put("correo", "Ingresa un correo válido");
        }
        String telefono = Texto.limpio(dto.getTelefono());
        if (!telefono.isEmpty()) {
            long digitos = telefono.chars().filter(Character::isDigit).count();
            if (!TELEFONO.matcher(telefono).matches()) {
                errores.put("telefono", "Usa solo números, espacios y un + inicial");
            } else if (digitos < 8 || digitos > 12) {
                errores.put("telefono", "El teléfono debe tener entre 8 y 12 dígitos");
            }
        }
        ValidacionException.lanzarSiHay(errores);
        return organizacion;
    }

    private void toEntity(ContactoDto dto, Contacto contacto, Organizacion organizacion) {
        contacto.setNombre(Texto.limpio(dto.getNombre()));
        contacto.setOrganizacion(organizacion);
        contacto.setCargo(Texto.limpio(dto.getCargo()));
        contacto.setArea(dto.getArea());
        contacto.setCorreo(Texto.limpio(dto.getCorreo()));
        contacto.setTelefono(Texto.limpio(dto.getTelefono()));
        contacto.setMedioPreferente(dto.getMedioPreferente());
        contacto.setEstado(dto.getEstado());
        contacto.setFechaUltimoContacto(dto.getFechaUltimoContacto());
        contacto.setObservaciones(Texto.limpio(dto.getObservaciones()));
    }

    private ContactoDto toDto(Contacto contacto) {
        return ContactoDto.builder()
                .id(contacto.getId())
                .nombre(contacto.getNombre())
                .organizacionId(contacto.getOrganizacion().getId())
                .organizacionNombre(contacto.getOrganizacion().getNombre())
                .cargo(contacto.getCargo())
                .area(contacto.getArea())
                .correo(contacto.getCorreo())
                .telefono(contacto.getTelefono())
                .medioPreferente(contacto.getMedioPreferente())
                .estado(contacto.getEstado())
                .fechaUltimoContacto(contacto.getFechaUltimoContacto())
                .observaciones(contacto.getObservaciones())
                .build();
    }
}
