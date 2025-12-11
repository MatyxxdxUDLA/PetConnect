package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Table(name = "solicitudes_adopcion")
@Getter @Setter
public class SolicitudAdopcion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int idSolicitud;
    
    @ManyToOne
    //@ColumnName("idAdoptante")
    @Required
    Adoptante adoptante;
    
    @ManyToOne
    //@ColumnName("idMascota")
    @Required
    Mascota mascota;
    
    @Column(length = 50)
    @Required
    String estado; // BORRADOR, ENVIADA, EN_EVALUACION, APROBADA, RECHAZADA, RETIRADA
    
    @Column(length = 500)
    String motivoSolicitud;
    
    @Column(length = 500)
    String motivoRechazo; // solo si es rechazada
    
    @ManyToOne
    //@ColumnName("idAdminEvaluador")
    Usuario adminEvaluador; // quien evaluó la solicitud
    
    @Column(length = 50)
    String responsableDecision; // nombre del responsable
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaCreacion;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaEnvio;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaEvaluacion;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaEntrega; // cuando se aprobó
    
    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL)
    Collection<HistorialSolicitud> historial;
    
    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL)
    Collection<SeguimientoPostAdopcion> seguimientos;
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = new java.util.Date();
        estado = "BORRADOR";
    }
}
