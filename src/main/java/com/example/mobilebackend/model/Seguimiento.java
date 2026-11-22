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
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Acción del historial de una oportunidad (también los cambios de estado automáticos). */
@Entity
@Table(name = "seguimientos")
@Getter
@Setter
@NoArgsConstructor
public class Seguimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // El historial pertenece a la oportunidad: si se elimina, se elimina con ella.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oportunidad_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Oportunidad oportunidad;

    // Usuario que registró la acción.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Usuario usuario;

    @Column(nullable = false, length = 60)
    private String tipoAccion;

    // "Hora de reloj": medianoche UTC del día + los minutos de la hora (igual que en la app).
    @Column(nullable = false)
    private Long fechaHora;

    @Column(nullable = false, length = 2000)
    private String resultado;

    // Si se elimina el contacto, la acción queda en el historial sin contacto.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contacto_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Contacto contacto;

    @Column(nullable = false, length = 60)
    private String proximaAccion = "";

    // Día del próximo seguimiento (medianoche UTC), o null si no hay próxima acción.
    private Long fechaProximoSeguimiento;

    @Column(nullable = false, length = 2000)
    private String observaciones = "";
}
