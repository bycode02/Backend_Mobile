package com.example.mobilebackend.service;

import com.example.mobilebackend.dto.EventoDto;
import com.example.mobilebackend.exception.ConflictoException;
import com.example.mobilebackend.exception.RecursoNoEncontradoException;
import com.example.mobilebackend.exception.ValidacionException;
import com.example.mobilebackend.model.Evento;
import com.example.mobilebackend.model.Organizacion;
import com.example.mobilebackend.repository.EventoRepository;
import com.example.mobilebackend.repository.OportunidadRepository;
import com.example.mobilebackend.repository.OrganizacionRepository;
import com.example.mobilebackend.util.Catalogos;
import com.example.mobilebackend.util.Texto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventoService {

    private final EventoRepository eventoRepository;
    private final OrganizacionRepository organizacionRepository;
    private final OportunidadRepository oportunidadRepository;

    /** Todos los filtros son opcionales; desde/hasta comparan la fecha del evento (medianoche UTC). */
    public List<EventoDto> listar(String texto, Long organizacionId, Long desde, Long hasta) {
        return eventoRepository.buscar(Texto.busqueda(texto), organizacionId, desde, hasta)
                .stream().map(this::toDto).toList();
    }

    public EventoDto buscar(Long id) {
        return toDto(obtener(id));
    }

    @Transactional
    public EventoDto crear(EventoDto dto) {
        Organizacion organizacion = validar(dto);
        Evento evento = new Evento();
        toEntity(dto, evento, organizacion);
        return toDto(eventoRepository.save(evento));
    }

    @Transactional
    public EventoDto actualizar(Long id, EventoDto dto) {
        Evento evento = obtener(id);
        Organizacion organizacion = validar(dto);
        toEntity(dto, evento, organizacion);
        return toDto(eventoRepository.save(evento));
    }

    /** Como en la app: no se elimina un evento que todavía tiene oportunidades. */
    @Transactional
    public void eliminar(Long id) {
        Evento evento = obtener(id);
        if (oportunidadRepository.existsByEventoId(id)) {
            throw new ConflictoException("No se puede eliminar: el evento tiene oportunidades asociadas");
        }
        eventoRepository.delete(evento);
    }

    private Evento obtener(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el evento " + id));
    }

    /** Reglas de EventoValidator que no cubren las anotaciones; devuelve la organización ya buscada. */
    private Organizacion validar(EventoDto dto) {
        Map<String, String> errores = new LinkedHashMap<>();
        if (!Catalogos.TIPOS.contains(dto.getTipo())) {
            errores.put("tipo", "Selecciona un tipo válido");
        }
        if (dto.getHoraTermino() <= dto.getHoraInicio()) {
            errores.put("horaTermino", "Debe ser posterior a la hora de inicio");
        }
        Organizacion organizacion = organizacionRepository.findById(dto.getOrganizacionId()).orElse(null);
        if (organizacion == null) {
            errores.put("organizacionId", "La organización seleccionada no existe");
        }
        ValidacionException.lanzarSiHay(errores);
        return organizacion;
    }

    private void toEntity(EventoDto dto, Evento evento, Organizacion organizacion) {
        evento.setNombre(Texto.limpio(dto.getNombre()));
        evento.setTipo(dto.getTipo());
        evento.setDescripcion(Texto.limpio(dto.getDescripcion()));
        evento.setFechaInicio(dto.getFechaInicio());
        evento.setHoraInicio(dto.getHoraInicio());
        evento.setHoraTermino(dto.getHoraTermino());
        evento.setComuna(Texto.limpio(dto.getComuna()));
        evento.setRegion(Texto.limpio(dto.getRegion()));
        evento.setOrganizacion(organizacion);
        evento.setPublicoEsperado(Texto.limpio(dto.getPublicoEsperado()));
        evento.setCondiciones(Texto.limpio(dto.getCondiciones()));
    }

    private EventoDto toDto(Evento evento) {
        return EventoDto.builder()
                .id(evento.getId())
                .nombre(evento.getNombre())
                .tipo(evento.getTipo())
                .descripcion(evento.getDescripcion())
                .fechaInicio(evento.getFechaInicio())
                .horaInicio(evento.getHoraInicio())
                .horaTermino(evento.getHoraTermino())
                .comuna(evento.getComuna())
                .region(evento.getRegion())
                .organizacionId(evento.getOrganizacion().getId())
                .organizacionNombre(evento.getOrganizacion().getNombre())
                .publicoEsperado(evento.getPublicoEsperado())
                .condiciones(evento.getCondiciones())
                .build();
    }
}
