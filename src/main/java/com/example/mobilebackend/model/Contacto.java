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
@Table(name = "contactos")
@Getter
@Setter
@NoArgsConstructor
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    // Sin @OnDelete: la base impide borrar una organización que todavía tiene contactos.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organizacion_id", nullable = false)
    private Organizacion organizacion;

    @Column(nullable = false, length = 100)
    private String cargo;

    @Column(nullable = false, length = 60)
    private String area;

    @Column(nullable = false, length = 150)
    private String correo = "";

    @Column(nullable = false, length = 20)
    private String telefono = "";

    @Column(nullable = false, length = 40)
    private String medioPreferente;

    @Column(nullable = false, length = 40)
    private String estado;

    private Long fechaUltimoContacto;

    @Column(nullable = false, length = 2000)
    private String observaciones = "";
}
