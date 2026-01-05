package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import com.petconnect.petconnect.util.*;

import lombok.*;

@Entity
@Getter @Setter
@Table(name = "solicitudes_adopcion")
// SIN TEXT BLOCKS - usando @View simple
@View(name = "detalle", members = 
    "# Información General;" +
    "idSolicitud [readOnly];" +
    "adoptante;" +
    "mascota;" +
    "estado;" +
    "# Información de la Solicitud;" +
    "motivoSolicitud;" +
    "motivoRechazo [readOnly];" +
    "adminEvaluador;" +
    "# Fechas [readOnly];" +
    "fechaCreacion;" +
    "fechaEnvio;" +
    "fechaEvaluacion;" +
    "fechaEntrega;" +
    "# Historial y Seguimientos;" +
    "historial;" +
    "seguimientos"
)
@Tab(properties = "idSolicitud, adoptante.nombreCompleto, mascota.nombre, estado, fechaCreacion, fechaEvaluacion")
public class SolicitudAdopcion {
    
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @ReadOnly
    @DisplaySize(5)
    private Integer idSolicitud;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_adoptante", nullable = false)
    @DescriptionsList(descriptionProperties = "nombreCompleto, email")
    @Required
    private Adoptante adoptante;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_mascota", nullable = false)
    @DescriptionsList(descriptionProperties = "nombre, especie, estado")
    @Required
    private Mascota mascota;
    
    @Column(length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
    @Required
    private EstadoSolicitud estado;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String motivoSolicitud;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    @ReadOnly
    private String motivoRechazo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_admin_evaluador")
    @DescriptionsList(descriptionProperties = "nombreUsuario, email")
    private Usuario adminEvaluador;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaCreacion;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaEnvio;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaEvaluacion;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaEntrega;
    
    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true)
    @ListProperties("fechaCambio, estadoAnterior, estadoNuevo, descripcionCambio, usuarioResponsable.nombreUsuario")
    @ReadOnly
    private Collection<HistorialSolicitud> historial = new ArrayList<>();
    
    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true)
    @ListProperties("tipo, estado, fechaProgramada, voluntarioAsignado.nombreUsuario")
    @ReadOnly
    private Collection<SeguimientoPostAdopcion> seguimientos = new ArrayList<>();
    
    // ===== MÉTODOS DE NEGOCIO =====
    
    public void enviar() {
        // Validar antes de cambiar estado
    	ValidadorAdopcion.validarYlanzarExcepcion(this.adoptante, this.mascota);
        
        if (EstadoSolicitud.BORRADOR.equals(this.estado)) {
            this.estado = EstadoSolicitud.ENVIADA;
            this.fechaEnvio = new Date();
            this.mascota.reservar();
        }
    }
    
    /**
     * Método para verificar elegibilidad sin lanzar excepción
     */
    public String verificarElegibilidad() {
        return ValidadorAdopcion.validarYMensaje(this.adoptante, this.mascota);
    }
    
    /**
     * Método para ver si es elegible
     */
    public boolean esElegible() {
        return ValidadorAdopcion.esElegible(this.adoptante, this.mascota);
    }
    
    public void iniciarEvaluacion() {
        if (EstadoSolicitud.ENVIADA.equals(this.estado)) {
            this.estado = EstadoSolicitud.EN_EVALUACION;
        }
    }
    
    public void aprobar(Usuario administrador) {
        if (!EstadoSolicitud.APROBADA.equals(this.estado)) {
            this.estado = EstadoSolicitud.APROBADA;
            this.adminEvaluador = administrador;
            this.fechaEvaluacion = new Date();
            this.fechaEntrega = new Date();
            this.mascota.marcarAdoptada();
        }
    }
    
    public void rechazar(Usuario administrador, String motivo) {
        if (!EstadoSolicitud.APROBADA.equals(this.estado)) {
            this.estado = EstadoSolicitud.RECHAZADA;
            this.adminEvaluador = administrador;
            this.motivoRechazo = motivo;
            this.fechaEvaluacion = new Date();
            this.mascota.liberarReserva();
        }
    }
    
    public void retirar(String razonRetiro) {
        if (!EstadoSolicitud.APROBADA.equals(this.estado)) {
            this.estado = EstadoSolicitud.RETIRADA;
            this.motivoRechazo = razonRetiro;
            if (this.mascota.estaReservada()) {
                this.mascota.liberarReserva();
            }
        }
    }
    
    public boolean estaAprobada() {
        return EstadoSolicitud.APROBADA.equals(this.estado);
    }
    
    public boolean estaRechazada() {
        return EstadoSolicitud.RECHAZADA.equals(this.estado);
    }
    
    public boolean estaEnEstadoFinal() {
        return EstadoSolicitud.APROBADA.equals(this.estado) || 
               EstadoSolicitud.RECHAZADA.equals(this.estado) || 
               EstadoSolicitud.RETIRADA.equals(this.estado);
    }

    
    @Transient
    @Stereotype("INTEGER")
    @ReadOnly
    public Long getDiasDesdeCreacion() {
        if (fechaCreacion == null) return 0L;
        long diferencia = System.currentTimeMillis() - fechaCreacion.getTime();
        return diferencia / (1000 * 60 * 60 * 24);
    }
    
    @Transient
    @Stereotype("INTEGER")
    @ReadOnly
    public Long getDiasHastaDecision() {
        if (fechaCreacion == null || fechaEvaluacion == null) return null;
        long diferencia = fechaEvaluacion.getTime() - fechaCreacion.getTime();
        return diferencia / (1000 * 60 * 60 * 24);
    }
    
    // ========== LISTENERS DE VALIDACIÓN (CRITALES) ==========
    
    /**
     * Se ejecuta ANTES de crear una nueva solicitud
     * Inicializa fechas y estado por defecto
     */
    @PrePersist
    protected void onCreate() {
        fechaCreacion = new Date();
        if (estado == null) estado = EstadoSolicitud.BORRADOR;
    }
    
    /**
     * Se ejecuta ANTES de guardar (CREATE o UPDATE)
     * Valida que el adoptante sea VALIDADO y la mascota sea DISPONIBLE
     * 
     * ESTA ES LA VALIDACIÓN PRINCIPAL
     * 
     * Si falla, lanza excepción que OpenXava captura y muestra al usuario
     */
    @PreUpdate
    protected void validarAntesDePersistir() {
        // Solo validar si el estado es ENVIADA (no en BORRADOR)
        if (EstadoSolicitud.ENVIADA.equals(this.estado)) {
            // Validar usando ValidadorAdopcion
            ValidadorAdopcion.validarYlanzarExcepcion(this.adoptante, this.mascota);
        }
    }
    
    // ===== ENUM =====
    
    public enum EstadoSolicitud {
        BORRADOR, ENVIADA, EN_EVALUACION, APROBADA, RECHAZADA, RETIRADA
    }
}