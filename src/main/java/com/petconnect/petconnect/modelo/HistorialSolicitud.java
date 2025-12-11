package com.petconnect.petconnect.modelo;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Table(name = "historial_solicitudes")
@Getter @Setter
public class HistorialSolicitud {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int idRegistroHistorial;
    
    @ManyToOne
    //@ColumnName("idSolicitud")
    @Required
    SolicitudAdopcion solicitud;
    
    @Column(length = 50)
    @Required
    String estadoAnterior;
    
    @Column(length = 50)
    @Required
    String estadoNuevo;
    
    @Column(length = 200)
    String descripcionCambio;
    
    @ManyToOne
    //@ColumnName("idUsuarioResponsable")
    Usuario usuarioResponsable;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaCambio;
    
    @PrePersist
    protected void onCreate() {
        fechaCambio = new java.util.Date();
    }
}
