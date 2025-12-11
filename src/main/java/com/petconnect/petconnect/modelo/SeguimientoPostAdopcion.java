package com.petconnect.petconnect.modelo;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Table(name = "seguimientos_post_adopcion")
@Getter @Setter
public class SeguimientoPostAdopcion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int idSeguimiento;
    
    @ManyToOne
    //@ColumnName("idSolicitud")
    @Required
    SolicitudAdopcion solicitud;
    
    @Column(length = 50)
    @Required
    String tipo; // VISITA, LLAMADA, EMAIL, OTRO
    
    @Column(length = 50)
    String estado; // PROGRAMADO, COMPLETADO, PENDIENTE, CANCELADO
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaProgramada;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaEjecucion;
    
    @ManyToOne
    //@ColumnName("idVoluntario")
    Usuario voluntarioAsignado;
    
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    String reporteHallazgos; // Observaciones detalladas de la visita
    
    @Column(length = 50)
    String estadoAdaptacion; // EXCELENTE, BUENO, ACEPTABLE, PROBLEMATICO
    
    @Column(length = 500)
    String observacionesAdoptante;
    
    @Column(length = 500)
    String observacionesMascota;
    
    @Column(length = 500)
    String recomendaciones;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaCreacion;
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = new java.util.Date();
        estado = "PROGRAMADO";
    }
}
