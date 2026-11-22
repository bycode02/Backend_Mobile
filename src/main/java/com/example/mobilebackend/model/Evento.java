package com.example.mobilebackend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "eventos", indexes = @Index(name = "idx_eventos_fecha_inicio", columnList = "fechaInicio"))
@Getter
@Setter
@NoArgsConstructor
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, length = 60)
    private String tipo;

    @Column(nullable = false, length = 2000)
    private String descripcion = "";

    // Día del evento: medianoche UTC en milisegundos (lo que entrega el DatePicker de la app).
    @Column(nullable = false)
    private Long fechaInicio;

    // Minutos desde la medianoche (9:30 = 570).
    @Column(nullable = false)
    private Integer horaInicio;

    @Column(nullable = false)
    private Integer horaTermino;

    @Column(nullable = false, length = 100)
    private String comuna;

    @Column(nullable = false, length = 100)
    private String region;

    // Sin @OnDelete: la base impide borrar una organización que todavía tiene eventos.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizacion_id", nullable = false)
    private Organizacion organizacion;

    @Column(nullable = false, length = 200)
    private String publicoEsperado;

    @Column(nullable = false, length = 2000)
    private String condiciones = "";
}
