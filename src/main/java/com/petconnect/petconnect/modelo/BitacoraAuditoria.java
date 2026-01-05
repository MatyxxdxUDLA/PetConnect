package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Getter @Setter
@Table(name = "bitacora_auditoria")
public class BitacoraAuditoria {
    
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @Hidden
    private Long idRegistroAuditoria;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario")
    @DescriptionsList(descriptionProperties = "nombreUsuario, email")
    private Usuario usuario;
    
    @Column(length = 100, nullable = false)
    @Required
    private String tipoAccion;
    
    @Column(length = 100, nullable = false)
    @Required
    private String entidad;
    
    @Column(length = 50)
    private String idEntidad;
    
    @Lob
    @Stereotype("MEMO")
    private String detalles;
    
    @Column(length = 200)
    private String direccionIP;
    
    @Temporal(TemporalType.TIMESTAMP)
    private Date fechaHora;
    
    @PrePersist
    protected void onCreate() {
        fechaHora = new Date();
    }
}