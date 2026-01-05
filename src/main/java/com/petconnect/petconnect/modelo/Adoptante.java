package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import com.petconnect.petconnect.modelo.SolicitudAdopcion.*;
import com.petconnect.petconnect.util.*;

import lombok.*;

@Entity
@Getter @Setter
@Table(name = "adoptantes")
// SIN TEXT BLOCKS - usando vista simple
@View(name = "conDetalles", members = 
    "# Datos Personales;" +
    "nombreCompleto;" +
    "email;" +
    "numeroDocumento;" +
    "telefonoContacto;" +
    "# Dirección;" +
    "direccion;" +
    "provincia;" +
    "ciudad;" +
    "# Información de Vivienda;" +
    "tipoVivienda;" +
    "esArrendada;" +
    "# Información Adicional;" +
    "experienciaAnimales;" +
    "motivoAdopcion;" +
    "# Estado y Fechas;" +
    "estado;" +
    "fechaRegistro [readOnly];" +
    "fechaValidacion [readOnly];" +
    "# Solicitudes;" +
    "solicitudes"
)
@Tab(properties = "nombreCompleto, email, telefonoContacto, estado, fechaRegistro, numeroSolicitudes")
public class Adoptante {
    
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @Hidden
    private Integer idAdoptante;
    
    @Column(length = 100, nullable = false)
    @Required
    private String nombreCompleto;
    
    @Column(length = 100, unique = true, nullable = false)
    @Stereotype("EMAIL")
    @Required
    private String email;
    
    @Column(length = 20, nullable = false)
    @Required
    private String numeroDocumento;
    
    @Column(length = 20, nullable = false)
    @Stereotype("TELEPHONE")
    @Required
    private String telefonoContacto;
    
    @Column(length = 200, nullable = false)
    @Required
    private String direccion;
    
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private CiudadEcuador ciudad;
    
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private ProvinciaEcuador provincia;
    
    @Column(length = 10)
    private String codigoPostal;
    
    @Column(length = 100)
    @Enumerated(EnumType.STRING)
    private TipoVivienda tipoVivienda;
    
    @Column
    private Boolean esArrendada;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String experienciaAnimales;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String motivoAdopcion;
    
    @Column(length = 50)
    @Enumerated(EnumType.STRING)
    private EstadoAdoptante estado;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaRegistro;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaValidacion;
    
    @OneToMany(mappedBy = "adoptante", cascade = CascadeType.ALL, orphanRemoval = true)
    @ListProperties("idSolicitud, mascota.nombre, estado, fechaCreacion")
    @ReadOnly
    private Collection<SolicitudAdopcion> solicitudes = new ArrayList<>();
    
    // ===== MÉTODOS DE NEGOCIO =====
    
    @Transient
    @Stereotype("INTEGER")
    @ReadOnly
    public int getNumeroSolicitudes() {
        return (solicitudes != null) ? solicitudes.size() : 0;
    }
    
    public boolean estaValidado() {
        return EstadoAdoptante.VALIDADO.equals(this.estado);
    }
    
    public boolean fueRechazado() {
        return EstadoAdoptante.RECHAZADO.equals(this.estado);
    }
    
    public boolean estaSuspendido() {
        return EstadoAdoptante.SUSPENDIDO.equals(this.estado);
    }
    
    public void validar() {
        this.estado = EstadoAdoptante.VALIDADO;
        this.fechaValidacion = new Date();
    }
    
    public void rechazar() {
        this.estado = EstadoAdoptante.RECHAZADO;
        this.fechaValidacion = new Date();
    }
    
    public void suspender() {
        this.estado = EstadoAdoptante.SUSPENDIDO;
    }
    
    public void reactivar() {
        if (this.estaSuspendido()) {
            this.estado = EstadoAdoptante.VALIDADO;
            this.fechaValidacion = new Date();
        }
    }
    
    public long getAdopcionesExitosas() {
        if (solicitudes == null) return 0;
        return solicitudes.stream()
            .filter(s -> EstadoSolicitud.APROBADA.equals(s.getEstado()))
            .count();
    }
    
    public boolean puedeAdoptar() {
        return this.estaValidado() && !this.estaSuspendido();
    }
    
    public String puedeAdoptarMascota(Mascota mascota) {
        return ValidadorAdopcion.validarYMensaje(this, mascota);
    }
    
    /**
     * Método para obtener estadísticas
     */
    @Transient
    @Stereotype("MEMO")
    @ReadOnly
    public String getEstadisticasAdopcion() {
        return ValidadorAdopcion.obtenerEstadisticasAdoptante(this);
    }
    
    @PrePersist
    protected void onCreate() {
        fechaRegistro = new Date();
        if (estado == null) estado = EstadoAdoptante.REGISTRADO;
    }
    
    // ===== ENUMS =====
    
    public enum EstadoAdoptante {
        REGISTRADO, VALIDADO, RECHAZADO, SUSPENDIDO
    }
    
    public enum ProvinciaEcuador {
        PICHINCHA, GUAYAS
    }
    
    public enum CiudadEcuador {
        // Pichincha
        QUITO, CAYAMBE, MEJIA,
        // Guayas
        GUAYAQUIL, DURAN, SAMBORONDON
    }
    
    public enum TipoVivienda {
        CASA, APARTAMENTO, DEPARTAMENTO, DUPLEX, TOWNHOUSE, OTRO
    }
}