package com.example.mobilebackend.repository;

import com.example.mobilebackend.model.Oportunidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OportunidadRepository extends JpaRepository<Oportunidad, Long> {

    /**
     * Búsqueda con filtros opcionales (cada parámetro null se ignora), igual que los
     * filtros de la lista en la app. Los JOIN FETCH traen responsable, evento y
     * organización en la misma consulta (sin una consulta extra por cada oportunidad).
     * texto (en minúsculas) busca en el nombre de la oportunidad y en el del evento.
     */
    @Query("""
            SELECT o FROM Oportunidad o
            LEFT JOIN FETCH o.responsable r
            JOIN FETCH o.evento e
            JOIN FETCH e.organizacion org
            WHERE (:texto IS NULL
                   OR LOWER(o.nombre) LIKE CONCAT('%', :texto, '%')
                   OR LOWER(e.nombre) LIKE CONCAT('%', :texto, '%'))
              AND (:estado IS NULL OR o.estado = :estado)
              AND (:tipo IS NULL OR o.tipo = :tipo)
              AND (:prioridad IS NULL OR o.prioridad = :prioridad)
              AND (:responsableId IS NULL OR r.id = :responsableId)
              AND (:organizacionId IS NULL OR org.id = :organizacionId)
              AND (:comuna IS NULL OR e.comuna = :comuna)
              AND (:region IS NULL OR e.region = :region)
              AND (:desde IS NULL OR e.fechaInicio >= :desde)
              AND (:hasta IS NULL OR e.fechaInicio <= :hasta)
            ORDER BY o.ultimaActualizacion DESC, o.id DESC
            """)
    List<Oportunidad> buscar(@Param("texto") String texto,
                             @Param("estado") String estado,
                             @Param("tipo") String tipo,
                             @Param("prioridad") String prioridad,
                             @Param("responsableId") Long responsableId,
                             @Param("organizacionId") Long organizacionId,
                             @Param("comuna") String comuna,
                             @Param("region") String region,
                             @Param("desde") Long desde,
                             @Param("hasta") Long hasta);

    /** Una oportunidad con todo su detalle. */
    @Query("""
            SELECT o FROM Oportunidad o
            LEFT JOIN FETCH o.responsable
            JOIN FETCH o.evento e
            JOIN FETCH e.organizacion
            WHERE o.id = :id
            """)
    Optional<Oportunidad> buscarDetalle(@Param("id") Long id);

    boolean existsByEventoId(Long eventoId);
}
