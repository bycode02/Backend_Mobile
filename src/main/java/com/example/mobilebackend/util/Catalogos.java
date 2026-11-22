package com.example.mobilebackend.util;

import java.util.List;

/** Las mismas listas de Opciones.kt de la app. El servidor rechaza valores que no estén aquí. */
public final class Catalogos {

    public static final List<String> TIPOS = List.of(
            "Evento corporativo", "Feria empresarial", "Actividad municipal", "Jornada de beneficios",
            "Feria institucional", "Actividad de trabajadores", "Activación comercial", "Otra instancia relevante");

    public static final List<String> PRIORIDADES = List.of("Alta", "Media", "Baja");

    public static final List<String> POTENCIALES = List.of("Alto", "Medio", "Bajo");

    public static final List<String> ESTADOS = List.of(
            "Evento identificado", "Contacto pendiente", "Contacto realizado", "Propuesta enviada",
            "En espera de respuesta", "Participación confirmada", "Oportunidad descartada");

    public static final String ESTADO_INICIAL = "Evento identificado";

    public static final List<String> TIPOS_ORGANIZACION = List.of(
            "Empresa", "Municipalidad", "Institución pública", "Institución privada",
            "Organizador de eventos", "Centro comercial", "Asociación", "Otra entidad");

    public static final List<String> AREAS_CONTACTO = List.of(
            "Eventos", "Activaciones", "Marketing", "Comunicaciones",
            "Recursos Humanos", "Bienestar", "Beneficios", "Administración");

    public static final List<String> MEDIOS_CONTACTO = List.of("Correo", "Teléfono", "Reunión presencial", "Videollamada");

    public static final List<String> ESTADOS_CONTACTO = List.of("Por contactar", "Contactado", "Sin respuesta", "No disponible");

    public static final List<String> TIPOS_ACCION = List.of(
            "Investigación inicial", "Búsqueda de contacto", "Primer contacto",
            "Envío de presentación", "Envío de propuesta", "Solicitud de antecedentes", "Reunión",
            "Llamada", "Seguimiento", "Recepción de respuesta", "Confirmación", "Cierre");

    /** Tipo de los registros automáticos del historial (igual que SeguimientoEntity.TIPO_CAMBIO_ESTADO). */
    public static final String TIPO_CAMBIO_ESTADO = "Cambio de estado";

    private Catalogos() {
    }
}
