package com.petconnect.petconnect.modelo;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Table(name = "mascotas")
@Getter @Setter
public class Mascota {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int idMascota;
    
    @Column(length = 50)
    @Required
    String nombre;
    
    @Column(length = 20)
    @Required
    String especie; // PERRO, GATO, CONEJO, PAJARO, OTRO
    
    @Column(length = 50)
    String raza;
    
    @Column(length = 10)
    Integer edad; // en meses
    
    @Column(length = 20)
    String tamaño; // PEQUEÑO, MEDIANO, GRANDE
    
    @Column(length = 500)
    String descripcion;
    
    @Column(length = 50)
    @Required
    String estado; // DISPONIBLE, RESERVADA, ADOPTADA, FALLECIDA, DESCARTADA
    
    //@Lob
    //byte[] foto; // almacenar foto en BD
    
    @Column(length = 500)
    String observacionesSanitarias;
    
    @Column(length = 500)
    String observacionesConductuales;
    
    @Column(length = 50)
    String ubicacion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_administrador")  // CORRECCIÓN: Usar @JoinColumn
    @DescriptionsList  // OpenXava: Para mostrar combo/listado
    Usuario administrador; // quien registró la mascota
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaRegistro;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaActualizacion;
    
    @PrePersist
    protected void onCreate() {
        fechaRegistro = new java.util.Date();
        fechaActualizacion = new java.util.Date();
        if (estado == null) {
            estado = "DISPONIBLE";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        fechaActualizacion = new java.util.Date();
    }
}
