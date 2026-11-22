package com.example.mobilebackend.service;

import com.example.mobilebackend.dto.SeguimientoDto;
import com.example.mobilebackend.exception.RecursoNoEncontradoException;
import com.example.mobilebackend.exception.ValidacionException;
import com.example.mobilebackend.model.Contacto;
import com.example.mobilebackend.model.Oportunidad;
import com.example.mobilebackend.model.Seguimiento;
import com.example.mobilebackend.model.Usuario;
import com.example.mobilebackend.repository.ContactoRepository;
import com.example.mobilebackend.repository.OportunidadRepository;
import com.example.mobilebackend.repository.SeguimientoRepository;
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

/** Historial de acciones de cada oportunidad. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SeguimientoService {

    private final SeguimientoRepository seguimientoRepository;
    private final OportunidadRepository oportunidadRepository;
    private final UsuarioRepository usuarioRepository;
    private final ContactoRepository contactoRepository;

    public List<SeguimientoDto> todos() {
        return seguimientoRepository.todos().stream().map(this::toDto).toList();
    }

    public List<SeguimientoDto> historial(Long oportunidadId) {
        if (!oportunidadRepository.existsById(oportunidadId)) {
            throw new RecursoNoEncontradoException("No existe la oportunidad " + oportunidadId);
        }
        return seguimientoRepository.historial(oportunidadId).stream().map(this::toDto).toList();
    }

    /**
     * Registra una acción. Si trae nuevoEstado distinto del actual, en la misma transacción
     * cambia el estado de la oportunidad y deja el registro "Cambio de estado" en el historial.
     */
    @Transactional
    public SeguimientoDto registrar(Long oportunidadId, SeguimientoDto dto) {
        Oportunidad oportunidad = oportunidadRepository.buscarDetalle(oportunidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la oportunidad " + oportunidadId));
        long fechaHora = dto.getFechaHora() != null ? dto.getFechaHora() : FechaUtil.ahoraReloj();

        Map<String, String> errores = new LinkedHashMap<>();
        validarAccion(dto, fechaHora, errores);
        Usuario usuario = buscarUsuario(dto.getUsuarioId(), errores);
        Contacto contacto = buscarContacto(dto.getContactoId(), oportunidad, errores);
        String nuevoEstado = Texto.opcional(dto.getNuevoEstado());
        if (nuevoEstado != null && !Catalogos.ESTADOS.contains(nuevoEstado)) {
            errores.put("nuevoEstado", "Selecciona un estado válido");
        }
        ValidacionException.lanzarSiHay(errores);

        Seguimiento seguimiento = new Seguimiento();
        seguimiento.setOportunidad(oportunidad);
        seguimiento.setUsuario(usuario);
        seguimiento.setTipoAccion(dto.getTipoAccion());
        seguimiento.setFechaHora(fechaHora);
        seguimiento.setResultado(Texto.limpio(dto.getResultado()));
        seguimiento.setContacto(contacto);
        seguimiento.setProximaAccion(Texto.limpio(dto.getProximaAccion()));
        seguimiento.setFechaProximoSeguimiento(dto.getFechaProximoSeguimiento());
        seguimiento.setObservaciones(Texto.limpio(dto.getObservaciones()));
        seguimiento = seguimientoRepository.save(seguimiento);

        if (nuevoEstado != null && !nuevoEstado.equals(oportunidad.getEstado())) {
            String anterior = oportunidad.getEstado();
            oportunidad.setEstado(nuevoEstado);
            oportunidad.setUltimaActualizacion(System.currentTimeMillis());
            oportunidadRepository.save(oportunidad);
            registrarCambioEstado(oportunidad, usuario, anterior, nuevoEstado, fechaHora);
        }
        return toDto(seguimiento);
    }

    /** Constancia automática: "Contacto pendiente → Contacto realizado". También la usa OportunidadService. */
    @Transactional
    public void registrarCambioEstado(Oportunidad oportunidad, Usuario usuario,
                                      String estadoAnterior, String estadoNuevo, long fechaHora) {
        Seguimiento cambio = new Seguimiento();
        cambio.setOportunidad(oportunidad);
        cambio.setUsuario(usuario);
        cambio.setTipoAccion(Catalogos.TIPO_CAMBIO_ESTADO);
        cambio.setFechaHora(fechaHora);
        cambio.setResultado(estadoAnterior + " → " + estadoNuevo);
        seguimientoRepository.save(cambio);
    }

    /** Reglas de SeguimientoValidator. */
    private void validarAccion(SeguimientoDto dto, long fechaHora, Map<String, String> errores) {
        if (!Catalogos.TIPOS_ACCION.contains(dto.getTipoAccion())) {
            errores.put("tipoAccion", "Selecciona un tipo válido");
        }
        String proximaAccion = Texto.limpio(dto.getProximaAccion());
        Long fechaProximo = dto.getFechaProximoSeguimiento();
        if (fechaProximo != null && proximaAccion.isEmpty()) {
            errores.put("proximaAccion", "Indica la próxima acción");
        } else if (!proximaAccion.isEmpty() && !Catalogos.TIPOS_ACCION.contains(proximaAccion)) {
            errores.put("proximaAccion", "Selecciona una acción válida");
        }
        if (!proximaAccion.isEmpty() && fechaProximo == null) {
            errores.put("fechaProximoSeguimiento", "Indica la fecha del próximo seguimiento");
        } else if (fechaProximo != null && fechaProximo < FechaUtil.dia(fechaHora)) {
            errores.put("fechaProximoSeguimiento", "Debe ser igual o posterior a la fecha de la acción");
        }
    }

    private Usuario buscarUsuario(Long usuarioId, Map<String, String> errores) {
        if (usuarioId == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null) {
            errores.put("usuarioId", "El usuario no existe");
        }
        return usuario;
    }

    /** El contacto es opcional, pero debe ser de la organización del evento (la app solo ofrece esos). */
    private Contacto buscarContacto(Long contactoId, Oportunidad oportunidad, Map<String, String> errores) {
        if (contactoId == null) {
            return null;
        }
        Contacto contacto = contactoRepository.findById(contactoId).orElse(null);
        if (contacto == null) {
            errores.put("contactoId", "El contacto no existe");
            return null;
        }
        Long organizacionEvento = oportunidad.getEvento().getOrganizacion().getId();
        if (!contacto.getOrganizacion().getId().equals(organizacionEvento)) {
            errores.put("contactoId", "El contacto no pertenece a la organización del evento");
        }
        return contacto;
    }

    private SeguimientoDto toDto(Seguimiento seguimiento) {
        Usuario usuario = seguimiento.getUsuario();
        Contacto contacto = seguimiento.getContacto();
        return SeguimientoDto.builder()
                .id(seguimiento.getId())
                .oportunidadId(seguimiento.getOportunidad().getId())
                .usuarioId(usuario != null ? usuario.getId() : null)
                .usuarioNombre(usuario != null ? usuario.getNombre() : null)
                .tipoAccion(seguimiento.getTipoAccion())
                .fechaHora(seguimiento.getFechaHora())
                .resultado(seguimiento.getResultado())
                .contactoId(contacto != null ? contacto.getId() : null)
                .contactoNombre(contacto != null ? contacto.getNombre() : null)
                .proximaAccion(seguimiento.getProximaAccion())
                .fechaProximoSeguimiento(seguimiento.getFechaProximoSeguimiento())
                .observaciones(seguimiento.getObservaciones())
                .build();
    }
}
