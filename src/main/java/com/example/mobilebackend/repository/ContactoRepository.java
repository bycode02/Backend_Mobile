package com.example.mobilebackend.repository;

import com.example.mobilebackend.model.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {

    /** Contactos con su organización en una sola consulta; organizacionId null = todos. */
    @Query("""
            SELECT c FROM Contacto c
            JOIN FETCH c.organizacion o
            WHERE :organizacionId IS NULL OR o.id = :organizacionId
            ORDER BY c.nombre
            """)
    List<Contacto> buscar(@Param("organizacionId") Long organizacionId);

    boolean existsByOrganizacionId(Long organizacionId);
}
