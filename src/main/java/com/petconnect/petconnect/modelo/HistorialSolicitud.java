package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Getter @Setter
@Table(name = "historial_solicitudes")
public class HistorialSolicitud {
    
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @Hidden
    private Integer idRegistroHistorial;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_solicitud", nullable = false)
    @Required
    private SolicitudAdopcion solicitud;
    
    @Column(length = 50, nullable = false)
    @Required
    private String estadoAnterior;
    
    @Column(length = 50, nullable = false)
    @Required
    private String estadoNuevo;
    
    @Column(length = 200)
    private String descripcionCambio;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_responsable")
    @DescriptionsList(descriptionProperties = "nombreUsuario, email")
    private Usuario usuarioResponsable;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaCambio;
    
    @PrePersist
    protected void onCreate() {
        fechaCambio = new Date();
    }
}