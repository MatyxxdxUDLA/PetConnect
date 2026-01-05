package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Getter @Setter
@Table(name = "mascotas")
// Vista detallada con información completa
@View(name = "conDetalles", members = 
    "# Datos Personales;" +
    "nombre;" +
    "especie;" +
    "raza;" +
    "edad;" +
    "tamaño;" +
    "# Descripción e Información;" +
    "descripcion;" +
    "observacionesSanitarias;" +
    "observacionesConductuales;" +
    "# Ubicación;" +
    "ubicacion;" +
    "# Estado y Fechas;" +
    "estado;" +
    "fechaIngreso [readOnly];" +
    "fechaAdopcion [readOnly];" +
    "# Solicitudes;" +
    "solicitudes"
)
@Tab(properties = "nombre, especie, raza, tamaño, estado, fechaIngreso, numeroSolicitudes")
public class Mascota {
    
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    @Hidden
    private Integer idMascota;
    
    @Column(length = 100, nullable = false)
    @Required
    private String nombre;
    
    @Column(length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
    @Required
    private Especie especie;
    
    @Column(length = 100, nullable = false)
    @Required
    private String raza;
    
    @Column(nullable = false)
    @Required
    private Integer edad; // en meses
    
    @Column(length = 20, nullable = false)
    @Enumerated(EnumType.STRING)
    @Required
    private Tamaño tamaño;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String descripcion;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String observacionesSanitarias;
    
    @Column(length = 500)
    @Stereotype("MEMO")
    private String observacionesConductuales;
    
    @Column(length = 100, nullable = false)
    @Required
    private String ubicacion;
    
    @Column(length = 50, nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoMascota estado;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaIngreso;
    
    @Temporal(TemporalType.TIMESTAMP)
    @ReadOnly
    private Date fechaAdopcion;
    
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL, orphanRemoval = true)
    @ListProperties("idSolicitud, adoptante.nombreCompleto, estado, fechaCreacion")
    @ReadOnly
    private Collection<SolicitudAdopcion> solicitudes = new ArrayList<>();
    
    // ===== MÉTODOS DE NEGOCIO =====
    
    @Transient
    @Stereotype("INTEGER")
    @ReadOnly
    public int getNumeroSolicitudes() {
        return (solicitudes != null) ? solicitudes.size() : 0;
    }
    
    /**
     * Verifica si la mascota está disponible para adopción
     */
    public boolean estaDisponible() {
        return EstadoMascota.DISPONIBLE.equals(this.estado);
    }
    
    /**
     * Verifica si la mascota está reservada
     */
    public boolean estaReservada() {
        return EstadoMascota.RESERVADA.equals(this.estado);
    }
    
    /**
     * Verifica si la mascota ya fue adoptada
     */
    public boolean fueAdoptada() {
        return EstadoMascota.ADOPTADA.equals(this.estado);
    }
    
    /**
     * Cambia el estado de la mascota a RESERVADA
     * Se ejecuta cuando una solicitud es enviada
     */
    public void reservar() {
        if (this.estaDisponible()) {
            this.estado = EstadoMascota.RESERVADA;
        }
    }
    
    /**
     * Cambia el estado de la mascota a ADOPTADA
     * Se ejecuta cuando una solicitud es APROBADA
     */
    public void marcarAdoptada() {
        this.estado = EstadoMascota.ADOPTADA;
        this.fechaAdopcion = new Date();
    }
    
    /**
     * Libera la reserva (vuelve a DISPONIBLE)
     * Se ejecuta cuando una solicitud es RECHAZADA o RETIRADA
     */
    public void liberarReserva() {
        if (this.estaReservada()) {
            this.estado = EstadoMascota.DISPONIBLE;
        }
    }
    
    /**
     * Retorna el color del estado para visualización en UI
     */
    @Transient
    @Stereotype("LABEL")
    @ReadOnly
    public String getEstadoColor() {
        switch(this.estado) {
            case DISPONIBLE:
                return "#00AA00"; // Verde
            case RESERVADA:
                return "#FFA500"; // Naranja
            case ADOPTADA:
                return "#0000FF"; // Azul
            default:
                return "#000000"; // Negro
        }
    }
    
    /**
     * Retorna información legible del estado
     */
    @Transient
    @Stereotype("LABEL")
    @ReadOnly
    public String getEstadoTexto() {
        switch(this.estado) {
            case DISPONIBLE:
                return "✅ Disponible para adopción";
            case RESERVADA:
                return "⏳ Reservada (en evaluación)";
            case ADOPTADA:
                return "✔️ Adoptada";
            default:
                return "❓ Estado desconocido";
        }
    }
    
    /**
     * Retorna el rango de edad en años (para UI)
     */
    @Transient
    @Stereotype("INTEGER")
    @ReadOnly
    public String getEdadTexto() {
        if (edad == null) return "No especificada";
        
        if (edad < 12) {
            return "Cachorro (" + edad + " meses)";
        } else if (edad < 60) {
            int años = edad / 12;
            int meses = edad % 12;
            if (meses == 0) {
                return años + " año(s)";
            } else {
                return años + " año(s) y " + meses + " meses";
            }
        } else {
            int años = edad / 12;
            return "Adulto/Anciano (" + años + " años)";
        }
    }
    
    /**
     * Retorna información resumida de la mascota
     */
    @Transient
    @Stereotype("MEMO")
    @ReadOnly
    public String getResumen() {
        return String.format(
            "🐾 %s | %s %s | %s | %s | %s",
            nombre,
            especie.name(),
            raza,
            getEdadTexto(),
            tamaño.name(),
            getEstadoTexto()
        );
    }
    
    /**
     * Inicializa fechas automáticamente
     */
    @PrePersist
    protected void onCreate() {
        fechaIngreso = new Date();
        if (estado == null) estado = EstadoMascota.DISPONIBLE;
    }
    
    // ===== ENUMS =====
    
    public enum EstadoMascota {
        DISPONIBLE,  // Puede ser adoptada
        RESERVADA,   // Hay una solicitud en evaluación
        ADOPTADA     // Ya fue adoptada
    }
    
    public enum Especie {
        PERRO,
        GATO,
        PAJARO,
        CONEJO,
        ROEDOR,
        REPTIL,
        OTRO
    }
    
    public enum Tamaño {
        PEQUEÑO,   // Hasta 5 kg
        MEDIANO,   // 5 a 15 kg
        GRANDE,    // 15 a 30 kg
        MUY_GRANDE // Más de 30 kg
    }
}