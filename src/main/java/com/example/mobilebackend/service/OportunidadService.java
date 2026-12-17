package com.example.mobilebackend.service;

import com.example.mobilebackend.dto.OportunidadDto;
import com.example.mobilebackend.dto.OportunidadFiltro;
import com.example.mobilebackend.exception.RecursoNoEncontradoException;
import com.example.mobilebackend.exception.ValidacionException;
import com.example.mobilebackend.model.Evento;
import com.example.mobilebackend.model.Oportunidad;
import com.example.mobilebackend.model.Usuario;
import com.example.mobilebackend.repository.EventoRepository;
import com.example.mobilebackend.repository.OportunidadRepository;
import com.example.mobilebackend.repository.UsuarioRepository;
import com.example.mobilebackend.util.Catalogos;
import com.example.mobilebackend.util.FechaUtil;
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
public class OportunidadService {

    private final OportunidadRepository oportunidadRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;
    private final SeguimientoService seguimientoService;

    /** Búsqueda con los filtros de la lista de la app; los que vienen vacíos se ignoran. */
    public List<OportunidadDto> listar(OportunidadFiltro filtro) {
        return oportunidadRepository.buscar(
                        Texto.busqueda(filtro.getTexto()),
                        Texto.opcional(filtro.getEstado()),
                        Texto.opcional(filtro.getTipo()),
                        Texto.opcional(filtro.getPrioridad()),
                        filtro.getResponsableId(),
                        filtro.getOrganizacionId(),
                        Texto.opcional(filtro.getComuna()),
                        Texto.opcional(filtro.getRegion()),
                        filtro.getDesde(),
                        filtro.getHasta())
                .stream().map(this::toDto).toList();
    }

    public OportunidadDto buscar(Long id) {
        return toDto(obtener(id));
    }

    @Transactional
    public OportunidadDto crear(OportunidadDto dto) {
        Map<String, String> errores = new LinkedHashMap<>();
        Evento evento = buscarEvento(dto.getEventoId(), errores);
        Usuario responsable = buscarResponsable(dto.getResponsableId(), null, errores);
        validar(dto, errores);
        ValidacionException.lanzarSiHay(errores);

        long ahora = System.currentTimeMillis();
        Oportunidad oportunidad = new Oportunidad();
        toEntity(dto, oportunidad, evento, responsable);
        oportunidad.setFechaDeteccion(dto.getFechaDeteccion() != null ? dto.getFechaDeteccion() : ahora);
        oportunidad.setUltimaActualizacion(ahora);
        return toDto(oportunidadRepository.save(oportunidad));
    }

    /**
     * Actualiza la oportunidad. La fecha de detección no cambia. El responsable (encargado)
     * se puede cambiar por otro usuario activo. Si cambió el estado, queda el registro
     * "Cambio de estado" en el historial, a nombre de usuarioId (opcional).
     */
    @Transactional
    public OportunidadDto actualizar(Long id, OportunidadDto dto, Long usuarioId) {
        Oportunidad oportunidad = obtener(id);
        Map<String, String> errores = new LinkedHashMap<>();
        Evento evento = buscarEvento(dto.getEventoId(), errores);
        Usuario responsable = buscarResponsable(dto.getResponsableId(), oportunidad.getResponsable(), errores);
        Usuario autor = buscarAutor(usuarioId, errores);
        validar(dto, errores);
        ValidacionException.lanzarSiHay(errores);

        String estadoAnterior = oportunidad.getEstado();
        toEntity(dto, oportunidad, evento, responsable);
        oportunidad.setUltimaActualizacion(System.currentTimeMillis());
        oportunidad = oportunidadRepository.save(oportunidad);

        if (!estadoAnterior.equals(oportunidad.getEstado())) {
            seguimientoService.registrarCambioEstado(
                    oportunidad, autor, estadoAnterior, oportunidad.getEstado(), FechaUtil.ahoraReloj());
        }
        return toDto(oportunidad);
    }

    /** Su historial se elimina con ella (ON DELETE CASCADE). */
    @Transactional
    public void eliminar(Long id) {
        oportunidadRepository.delete(obtener(id));
    }

    private Oportunidad obtener(Long id) {
        return oportunidadRepository.buscarDetalle(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la oportunidad " + id));
    }

    /** Reglas de OportunidadValidator: los valores deben estar en las listas de la app. */
    private void validar(OportunidadDto dto, Map<String, String> errores) {
        if (!Catalogos.TIPOS.contains(dto.getTipo())) {
            errores.put("tipo", "Selecciona un tipo válido");
        }
        if (!Catalogos.PRIORIDADES.contains(dto.getPrioridad())) {
            errores.put("prioridad", "Selecciona una prioridad válida");
        }
        if (!Catalogos.POTENCIALES.contains(dto.getPotencial())) {
            errores.put("potencial", "Selecciona un potencial válido");
        }
        String estado = Texto.opcional(dto.getEstado());
        if (estado != null && !Catalogos.ESTADOS.contains(estado)) {
            errores.put("estado", "Selecciona un estado válido");
        }
    }

    /** Regla del equipo: el evento es obligatorio y debe existir. */
    private Evento buscarEvento(Long eventoId, Map<String, String> errores) {
        Evento evento = eventoRepository.findById(eventoId).orElse(null);
        if (evento == null) {
            errores.put("eventoId", "El evento seleccionado no existe");
        }
        return evento;
    }

    /**
     * Solo se puede asignar a un usuario activo. Si la oportunidad conserva su encargado
     * actual ({@code actual}), se acepta aunque esa cuenta se haya desactivado después,
     * para poder seguir editando sus otros datos.
     */
    private Usuario buscarResponsable(Long responsableId, Usuario actual, Map<String, String> errores) {
        if (responsableId == null) {
            return null;
        }
        Usuario responsable = usuarioRepository.findById(responsableId).orElse(null);
        if (responsable == null) {
            errores.put("responsableId", "El responsable seleccionado no existe");
        } else if (!responsable.isActivo() && (actual == null || !actual.getId().equals(responsableId))) {
            errores.put("responsableId", "El responsable seleccionado tiene la cuenta inactiva");
        }
        return responsable;
    }

    private Usuario buscarAutor(Long usuarioId, Map<String, String> errores) {
        if (usuarioId == null) {
            return null;
        }
        Usuario autor = usuarioRepository.findById(usuarioId).orElse(null);
        if (autor == null) {
            errores.put("usuarioId", "El usuario que realiza el cambio no existe");
        }
        return autor;
    }

    private void toEntity(OportunidadDto dto, Oportunidad oportunidad, Evento evento, Usuario responsable) {
        oportunidad.setNombre(Texto.limpio(dto.getNombre()));
        oportunidad.setTipo(dto.getTipo());
        oportunidad.setDescripcion(Texto.limpio(dto.getDescripcion()));
        oportunidad.setFuente(Texto.limpio(dto.getFuente()));
        oportunidad.setPrioridad(dto.getPrioridad());
        oportunidad.setPotencial(dto.getPotencial());
        String estado = Texto.opcional(dto.getEstado());
        if (estado != null) {
            oportunidad.setEstado(estado);
        } else if (oportunidad.getEstado() == null) {
            oportunidad.setEstado(Catalogos.ESTADO_INICIAL);
        }
        oportunidad.setObservaciones(Texto.limpio(dto.getObservaciones()));
        oportunidad.setResponsable(responsable);
        oportunidad.setReferenciaGeografica(Texto.limpio(dto.getReferenciaGeografica()));
        oportunidad.setEvento(evento);
    }

    private OportunidadDto toDto(Oportunidad oportunidad) {
        Usuario responsable = oportunidad.getResponsable();
        Evento evento = oportunidad.getEvento();
        return OportunidadDto.builder()
                .id(oportunidad.getId())
                .nombre(oportunidad.getNombre())
                .tipo(oportunidad.getTipo())
                .descripcion(oportunidad.getDescripcion())
                .fuente(oportunidad.getFuente())
                .prioridad(oportunidad.getPrioridad())
                .potencial(oportunidad.getPotencial())
                .estado(oportunidad.getEstado())
                .observaciones(oportunidad.getObservaciones())
                .responsableId(responsable != null ? responsable.getId() : null)
                .responsableNombre(responsable != null ? responsable.getNombre() : null)
                .fechaDeteccion(oportunidad.getFechaDeteccion())
                .ultimaActualizacion(oportunidad.getUltimaActualizacion())
                .referenciaGeografica(oportunidad.getReferenciaGeografica())
                .eventoId(evento.getId())
                .eventoNombre(evento.getNombre())
                .organizacionNombre(evento.getOrganizacion().getNombre())
                .eventoFecha(evento.getFechaInicio())
                .eventoComuna(evento.getComuna())
                .eventoRegion(evento.getRegion())
                .build();
    }
}
