package com.example.mobilebackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "oportunidades")
@Getter
@Setter
@NoArgsConstructor
public class Oportunidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String tipo;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(nullable = false, length = 200)
    private String fuente;

    @Column(nullable = false, length = 20)
    private String prioridad;

    @Column(nullable = false, length = 20)
    private String potencial;

    @Column(nullable = false, length = 40)
    private String estado;

    @Column(nullable = false, length = 2000)
    private String observaciones = "";

    // Usuario interno responsable. La base impide borrar un usuario que todavía es responsable.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private Usuario responsable;

    @Column(nullable = false)
    private Long fechaDeteccion;

    @Column(nullable = false)
    private Long ultimaActualizacion;

    @Column(nullable = false, length = 200)
    private String referenciaGeografica = "";

    // Regla del equipo: toda oportunidad pertenece a un evento (y por él, a una organización).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;
}
