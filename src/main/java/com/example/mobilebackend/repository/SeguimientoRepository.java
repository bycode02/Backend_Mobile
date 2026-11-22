package com.example.mobilebackend.repository;

import com.example.mobilebackend.model.Seguimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeguimientoRepository extends JpaRepository<Seguimiento, Long> {

    /** Historial de la oportunidad, lo más reciente primero (como en la app). */
    @Query("""
            SELECT s FROM Seguimiento s
            LEFT JOIN FETCH s.usuario
            LEFT JOIN FETCH s.contacto
            WHERE s.oportunidad.id = :oportunidadId
            ORDER BY s.fechaHora DESC, s.id DESC
            """)
    List<Seguimiento> historial(@Param("oportunidadId") Long oportunidadId);

    /** Todos los seguimientos (para que la app sincronice su copia local de una vez). */
    @Query("""
            SELECT s FROM Seguimiento s
            JOIN FETCH s.oportunidad
            LEFT JOIN FETCH s.usuario
            LEFT JOIN FETCH s.contacto
            ORDER BY s.fechaHora DESC, s.id DESC
            """)
    List<Seguimiento> todos();
}
