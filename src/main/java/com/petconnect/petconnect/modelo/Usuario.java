package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Getter @Setter
@Table(name = "usuarios")
// SIN TEXT BLOCKS - usando @Views tradicional
@Views({
    @View(name = "simple", members = "nombreUsuario; email; rol; estado"),
    @View(name = "detalle", members = 
        "nombreUsuario;" +
        "contrasena;" +
        "email;" +
        "rol;" +
        "estado;" +
        "fechaCreacion [readOnly];" +
        "fechaUltimoAcceso [readOnly]"
    )
})
@Tab(properties = "nombreUsuario, email, rol, estado, fechaCreacion")
public class Usuario {
    
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @Hidden
    private Integer idUsuario;
    
    @Column(length = 50, unique = true, nullable = false)
    @Required
    @DisplaySize(20)
    private String nombreUsuario;
    
    @Column(length = 100, nullable = false)
    @Stereotype("PASSWORD")
    @Required
    private String contrasena;
    
    @Column(length = 100, nullable = false)
    @Stereotype("EMAIL")
    @Required
    @DisplaySize(30)
    private String email;
    
    @Column(length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
    @Required
    private RolUsuario rol;
    
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private EstadoUsuario estado;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaCreacion;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaUltimoAcceso;
    
    // ===== MÉTODOS DE NEGOCIO =====
    
    public boolean esAdmin() {
        return RolUsuario.ADMIN.equals(this.rol);
    }
    
    public boolean esVoluntario() {
        return RolUsuario.VOLUNTARIO.equals(this.rol);
    }
    
    public boolean estaActivo() {
        return EstadoUsuario.ACTIVO.equals(this.estado);
    }
    
    public void registrarAcceso() {
        this.fechaUltimoAcceso = new Date();
    }
    
    public void desactivar() {
        this.estado = EstadoUsuario.INACTIVO;
    }
    
    public void activar() {
        this.estado = EstadoUsuario.ACTIVO;
    }
    
    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        if (estado == null) estado = EstadoUsuario.ACTIVO;
    }
    
    // ===== ENUMS =====
    
    public enum RolUsuario {
        ADMIN, VOLUNTARIO
    }
    
    public enum EstadoUsuario {
        ACTIVO, INACTIVO
    }
}
