package com.example.mobilebackend.repository;

import com.example.mobilebackend.model.Organizacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrganizacionRepository extends JpaRepository<Organizacion, Long> {

    /** texto (en minúsculas) busca en nombre, rubro y comuna; null = todas. */
    @Query("""
            SELECT o FROM Organizacion o
            WHERE :texto IS NULL
               OR LOWER(o.nombre) LIKE CONCAT('%', :texto, '%')
               OR LOWER(o.rubro)  LIKE CONCAT('%', :texto, '%')
               OR LOWER(o.comuna) LIKE CONCAT('%', :texto, '%')
            ORDER BY o.nombre
            """)
    List<Organizacion> buscar(@Param("texto") String texto);
}
