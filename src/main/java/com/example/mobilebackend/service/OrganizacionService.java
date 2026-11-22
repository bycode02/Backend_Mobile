package com.example.mobilebackend.service;

import com.example.mobilebackend.dto.OrganizacionDto;
import com.example.mobilebackend.exception.ConflictoException;
import com.example.mobilebackend.exception.RecursoNoEncontradoException;
import com.example.mobilebackend.exception.ValidacionException;
import com.example.mobilebackend.model.Organizacion;
import com.example.mobilebackend.repository.ContactoRepository;
import com.example.mobilebackend.repository.EventoRepository;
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
public class OrganizacionService {

    // Igual que OrganizacionValidator: "ejemplo.cl", "www.ejemplo.cl" o "https://www.ejemplo.cl/ruta".
    private static final Pattern SITIO_WEB = Pattern.compile("^(https?://)?[^\\s/.]+(\\.[^\\s/.]+)+(/\\S*)?$");

    private final OrganizacionRepository organizacionRepository;
    private final ContactoRepository contactoRepository;
    private final EventoRepository eventoRepository;

    public List<OrganizacionDto> listar(String texto) {
        return organizacionRepository.buscar(Texto.busqueda(texto)).stream().map(this::toDto).toList();
    }

    public OrganizacionDto buscar(Long id) {
        return toDto(obtener(id));
    }

    @Transactional
    public OrganizacionDto crear(OrganizacionDto dto) {
        validar(dto);
        Organizacion organizacion = new Organizacion();
        toEntity(dto, organizacion);
        return toDto(organizacionRepository.save(organizacion));
    }

    @Transactional
    public OrganizacionDto actualizar(Long id, OrganizacionDto dto) {
        Organizacion organizacion = obtener(id);
        validar(dto);
        toEntity(dto, organizacion);
        return toDto(organizacionRepository.save(organizacion));
    }

    /** Como en la app: no se elimina una organización con contactos o eventos asociados. */
    @Transactional
    public void eliminar(Long id) {
        Organizacion organizacion = obtener(id);
        if (contactoRepository.existsByOrganizacionId(id) || eventoRepository.existsByOrganizacionId(id)) {
            throw new ConflictoException("No se puede eliminar: la organización tiene contactos o eventos asociados");
        }
        organizacionRepository.delete(organizacion);
    }

    private Organizacion obtener(Long id) {
        return organizacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la organización " + id));
    }

    /** Reglas que no cubren las anotaciones del DTO. */
    private void validar(OrganizacionDto dto) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (!Catalogos.TIPOS_ORGANIZACION.contains(dto.getTipo())) {
            errores.put("tipo", "Selecciona un tipo válido");
        }
        String sitioWeb = Texto.limpio(dto.getSitioWeb());
        if (!sitioWeb.isEmpty() && !SITIO_WEB.matcher(sitioWeb).matches()) {
            errores.put("sitioWeb", "Ingresa un sitio web válido, por ejemplo www.ejemplo.cl");
        }
        ValidacionException.lanzarSiHay(errores);
    }

    private void toEntity(OrganizacionDto dto, Organizacion organizacion) {
        organizacion.setNombre(Texto.limpio(dto.getNombre()));
        organizacion.setTipo(dto.getTipo());
        organizacion.setRubro(Texto.limpio(dto.getRubro()));
        organizacion.setComuna(Texto.limpio(dto.getComuna()));
        organizacion.setRegion(Texto.limpio(dto.getRegion()));
        organizacion.setSitioWeb(Texto.limpio(dto.getSitioWeb()));
        organizacion.setObservaciones(Texto.limpio(dto.getObservaciones()));
    }

    private OrganizacionDto toDto(Organizacion organizacion) {
        return OrganizacionDto.builder()
                .id(organizacion.getId())
                .nombre(organizacion.getNombre())
                .tipo(organizacion.getTipo())
                .rubro(organizacion.getRubro())
                .comuna(organizacion.getComuna())
                .region(organizacion.getRegion())
                .sitioWeb(organizacion.getSitioWeb())
                .observaciones(organizacion.getObservaciones())
                .build();
    }
}
