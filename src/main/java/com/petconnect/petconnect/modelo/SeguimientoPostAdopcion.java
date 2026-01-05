package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Getter @Setter
@Table(name = "seguimientos_post_adopcion")
public class SeguimientoPostAdopcion {
    
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @Hidden
    private Integer idSeguimiento;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_solicitud", nullable = false)
    @Required
    private SolicitudAdopcion solicitud;
    
    @Column(length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
    @Required
    private TipoSeguimiento tipo;
    
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private EstadoSeguimiento estado;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaProgramada;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaEjecucion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_voluntario")
    @DescriptionsList(
        condition = "${rol} = 'VOLUNTARIO'",
        descriptionProperties = "nombreUsuario, email"
    )
    private Usuario voluntarioAsignado;
    
    @Lob
    @Stereotype("HTML_TEXT")
    private String reporteHallazgos;
    
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private EstadoAdaptacion estadoAdaptacion;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String observacionesAdoptante;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String observacionesMascota;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String recomendaciones;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCreacion;
    
    // ===== METODOS DE NEGOCIO =====
    
    public void completar() {
        this.estado = EstadoSeguimiento.COMPLETADO;
        this.fechaEjecucion = new Date();
    }
    
    public void marcarPendiente() {
        if (EstadoSeguimiento.PROGRAMADO.equals(this.estado) && 
            this.fechaProgramada != null && 
            this.fechaProgramada.before(new Date())) {
            this.estado = EstadoSeguimiento.PENDIENTE;
        }
    }
    
    public void cancelar() {
        this.estado = EstadoSeguimiento.CANCELADO;
    }
    
    public boolean estaCompletado() {
        return EstadoSeguimiento.COMPLETADO.equals(this.estado);
    }
    
    public boolean estaProgramado() {
        return EstadoSeguimiento.PROGRAMADO.equals(this.estado);
    }
    
    public boolean estaPendiente() {
        return EstadoSeguimiento.PENDIENTE.equals(this.estado);
    }
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        if (estado == null) estado = EstadoSeguimiento.PROGRAMADO;
    }
    
    // Enums
    public enum TipoSeguimiento {
        VISITA, LLAMADA, EMAIL, OTRO
    }
    
    public enum EstadoSeguimiento {
        PROGRAMADO, COMPLETADO, PENDIENTE, CANCELADO
    }
    
    public enum EstadoAdaptacion {
        EXCELENTE, BUENO, ACEPTABLE, PROBLEMATICO
    }
}