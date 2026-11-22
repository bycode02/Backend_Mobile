package com.example.mobilebackend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filtros opcionales de GET /api/oportunidades (query params). Los que no vienen se ignoran.
 * desde/hasta: rango de la fecha del evento (medianoche UTC), por ejemplo "próximos 7 días".
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OportunidadFiltro {
    private String texto;
    private String estado;
    private String tipo;
    private String prioridad;
    private Long responsableId;
    private Long organizacionId;
    private String comuna;
    private String region;
    private Long desde;
    private Long hasta;
}
