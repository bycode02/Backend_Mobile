package com.example.mobilebackend.repository;

import com.example.mobilebackend.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    /**
     * Eventos con su organización, ordenados por fecha. Cada filtro null se ignora.
     * texto (en minúsculas) busca en el nombre del evento y de la organización.
     */
    @Query("""
            SELECT e FROM Evento e
            JOIN FETCH e.organizacion o
            WHERE (:texto IS NULL
                   OR LOWER(e.nombre) LIKE CONCAT('%', :texto, '%')
                   OR LOWER(o.nombre) LIKE CONCAT('%', :texto, '%'))
              AND (:organizacionId IS NULL OR o.id = :organizacionId)
              AND (:desde IS NULL OR e.fechaInicio >= :desde)
              AND (:hasta IS NULL OR e.fechaInicio <= :hasta)
            ORDER BY e.fechaInicio, e.horaInicio
            """)
    List<Evento> buscar(@Param("texto") String texto,
                        @Param("organizacionId") Long organizacionId,
                        @Param("desde") Long desde,
                        @Param("hasta") Long hasta);

    boolean existsByOrganizacionId(Long organizacionId);
}
