package com.petconnect.petconnect.modelo;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Table(name = "usuarios")
@Getter @Setter
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int idUsuario;
    
    @Column(length = 50, unique = true)
    @Required
    String nombreUsuario;
    
    @Column(length = 100)
    @Required
    String contrasena;
    
    @Column(length = 100)
    @Required
    String email;
    
    @Column(length = 50)
    @Required
    String rol; // ADMIN, VOLUNTARIO
    
    @Column(length = 50)
    String estado; // ACTIVO, INACTIVO
    
    @Column(length = 500)
    String descripcion;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaCreacion;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaUltimoAcceso;
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = new java.util.Date();
        estado = "ACTIVO";
    }
}
