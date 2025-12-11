package com.petconnect.petconnect.modelo;

import java.util.*;

import javax.persistence.*;

import org.openxava.annotations.*;

import lombok.*;

@Entity
@Table(name = "adoptantes")
@Getter @Setter
public class Adoptante {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int idAdoptante;
    
    @Column(length = 100)
    @Required
    String nombreCompleto;
    
    @Column(length = 100, unique = true)
    @Required
    String email;
    
    @Column(length = 20)
    @Required
    String numeroDocumento; // cédula, pasaporte, etc
    
    @Column(length = 20)
    @Required
    String telefonoContacto;
    
    @Column(length = 200)
    @Required
    String direccion;
    
    @Column(length = 50)
    String ciudad;
    
    @Column(length = 50)
    String provincia;
    
    @Column(length = 10)
    String codigoPostal;
    
    @Column(length = 100)
    String tipoVivienda; // CASA, APARTAMENTO, OTRO
    
    @Column(length = 10)
    Boolean esArrendada;
    
    @Column(length = 500)
    String experienciaAnimales;
    
    @Column(length = 500)
    String motivoAdopcion;
    
    @Column(length = 50)
    String estado; // REGISTRADO, VALIDADO, RECHAZADO, SUSPENDIDO
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaRegistro;
    
    @Temporal(TemporalType.TIMESTAMP)
    java.util.Date fechaValidacion;
    
    @OneToMany(mappedBy = "adoptante", cascade = CascadeType.ALL)
    Collection<SolicitudAdopcion> solicitudes;
    
    @PrePersist
    protected void onCreate() {
        fechaRegistro = new java.util.Date();
        estado = "REGISTRADO";
    }
}
