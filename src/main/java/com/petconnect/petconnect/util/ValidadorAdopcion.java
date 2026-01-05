package com.petconnect.petconnect.util;

import com.petconnect.petconnect.modelo.*;
import com.petconnect.petconnect.modelo.Adoptante.*;
import com.petconnect.petconnect.modelo.Mascota.*;

/**
 * Clase utilitaria para centralizar las validaciones de elegibilidad de adopción.
 * 
 * Reglas de validación:
 * - El adoptante debe estar en estado VALIDADO
 * - El adoptante no debe estar SUSPENDIDO
 * - La mascota debe estar DISPONIBLE
 * - El adoptante debe poder adoptar
 * 
 * @author PetConnect Team
 * @version 1.0
 */
public class ValidadorAdopcion {
    
    /**
     * Valida si un adoptante puede adoptar una mascota específica.
     * Lanza una excepción si hay algún problema.
     * 
     * @param adoptante El adoptante a validar
     * @param mascota La mascota a validar
     * @throws IllegalStateException Si la validación falla
     */
    public static void validarYlanzarExcepcion(Adoptante adoptante, Mascota mascota) 
            throws IllegalStateException {
        
        String mensaje = validarYMensaje(adoptante, mascota);
        
        if (mensaje != null && !mensaje.isEmpty()) {
            throw new IllegalStateException(mensaje);
        }
    }
    
    /**
     * Valida si un adoptante puede adoptar una mascota específica.
     * Retorna un mensaje de error si hay algún problema, null si todo está bien.
     * 
     * @param adoptante El adoptante a validar
     * @param mascota La mascota a validar
     * @return Mensaje de error o null si la validación es exitosa
     */
    public static String validarYMensaje(Adoptante adoptante, Mascota mascota) {
        
        // Validar que el adoptante existe
        if (adoptante == null) {
            return "❌ ERROR: El adoptante no existe.";
        }
        
        // Validar que la mascota existe
        if (mascota == null) {
            return "❌ ERROR: La mascota no existe.";
        }
        
        // Validar estado del adoptante
        if (adoptante.getEstado() == null) {
            return "❌ ERROR: El adoptante no tiene un estado definido.";
        }
        
        // Validar que el adoptante esté VALIDADO
        if (!EstadoAdoptante.VALIDADO.equals(adoptante.getEstado())) {
            return crearMensajeEstadoAdoptante(adoptante.getEstado());
        }
        
        // Validar que el adoptante no esté suspendido
        if (adoptante.estaSuspendido()) {
            return "❌ ACCESO DENEGADO: Tu cuenta está suspendida. " +
                   "Contacta con el administrador para más información.";
        }
        
        // Validar estado de la mascota
        if (mascota.getEstado() == null) {
            return "❌ ERROR: La mascota no tiene un estado definido.";
        }
        
        // Validar que la mascota esté DISPONIBLE
        if (!EstadoMascota.DISPONIBLE.equals(mascota.getEstado())) {
            return crearMensajeEstadoMascota(mascota.getNombre(), mascota.getEstado());
        }
        
        // Si llegamos aquí, la validación es exitosa
        return null;
    }
    
    /**
     * Verifica si un adoptante ES elegible (sin lanzar excepción).
     * 
     * @param adoptante El adoptante a validar
     * @param mascota La mascota a validar
     * @return true si es elegible, false si no
     */
    public static boolean esElegible(Adoptante adoptante, Mascota mascota) {
        return validarYMensaje(adoptante, mascota) == null;
    }
    
    /**
     * Crea un mensaje descriptivo según el estado del adoptante.
     * 
     * @param estado El estado actual del adoptante
     * @return Mensaje descriptivo
     */
    private static String crearMensajeEstadoAdoptante(EstadoAdoptante estado) {
        switch(estado) {
            case REGISTRADO:
                return "⏳ PENDIENTE DE VALIDACIÓN: Tu solicitud aún está siendo evaluada. " +
                       "No puedes realizar adopciones hasta que sea validada. " +
                       "Te notificaremos cuando tu cuenta esté lista.";
            
            case RECHAZADO:
                return "❌ SOLICITUD RECHAZADA: Lamentablemente, tu solicitud de adopción fue rechazada. " +
                       "Puedes contactar con nuestro equipo para conocer los motivos.";
            
            case SUSPENDIDO:
                return "⛔ CUENTA SUSPENDIDA: Tu cuenta ha sido suspendida. " +
                       "Por favor, contacta con el administrador.";
            
            case VALIDADO:
                return "✅ Adoptante validado (esto no debería aparecer)";
            
            default:
                return "❌ ERROR: Estado desconocido del adoptante.";
        }
    }
    
    /**
     * Crea un mensaje descriptivo según el estado de la mascota.
     * 
     * @param nombreMascota El nombre de la mascota
     * @param estado El estado actual de la mascota
     * @return Mensaje descriptivo
     */
    private static String crearMensajeEstadoMascota(String nombreMascota, EstadoMascota estado) {
        switch(estado) {
            case DISPONIBLE:
                return "✅ Mascota disponible (esto no debería aparecer)";
            
            case RESERVADA:
                return "⏳ NO DISPONIBLE: " + nombreMascota + " está siendo evaluada " +
                       "en otra solicitud de adopción. " +
                       "Te notificaremos si la adopción no se concreta.";
            
            case ADOPTADA:
                return "✔️ YA ADOPTADA: " + nombreMascota + " ya fue adoptada. " +
                       "Echa un vistazo a nuestras otras mascotas disponibles.";
            
            default:
                return "❌ ERROR: Estado desconocido de la mascota.";
        }
    }
    
    /**
     * Obtiene estadísticas de adopción del adoptante (para UI).
     * 
     * @param adoptante El adoptante
     * @return String con estadísticas formateadas
     */
    public static String obtenerEstadisticasAdoptante(Adoptante adoptante) {
        if (adoptante == null) {
            return "Sin información disponible";
        }
        
        long adopcionesExitosas = adoptante.getAdopcionesExitosas();
        int totalSolicitudes = adoptante.getNumeroSolicitudes();
        String estado = adoptante.getEstado() != null ? adoptante.getEstado().toString() : "DESCONOCIDO";
        
        return String.format(
            "📊 ESTADÍSTICAS:\n" +
            "Estado: %s\n" +
            "Adopciones Exitosas: %d\n" +
            "Total de Solicitudes: %d\n" +
            "Tasa de Éxito: %s",
            estado,
            adopcionesExitosas,
            totalSolicitudes,
            totalSolicitudes > 0 ? String.format("%.1f%%", (adopcionesExitosas * 100.0) / totalSolicitudes) : "N/A"
        );
    }
}