package com.petconnect.petconnect.util;

import com.petconnect.petconnect.modelo.*;

/**
 * ValidadorAdopcion
 * 
 * Clase encargada de validar si un adoptante puede adoptar una mascota
 * Implementa las reglas de negocio para el proceso de adopción
 * 
 * @author PetConnect Team
 * @version 1.0
 */
public class ValidadorAdopcion {
    
    // ===== CONSTANTES DE VALIDACIÓN =====
    
    /** Máximo número de solicitudes activas permitidas por adoptante */
    private static final int MAX_SOLICITUDES_ACTIVAS = 3;
    
    // ===== MÉTODOS PRINCIPALES =====
    
    /**
     * Valida si un adoptante puede adoptar una mascota
     * Retorna el resultado de la validación sin lanzar excepciones
     * 
     * @param adoptante Adoptante que desea adoptar
     * @param mascota Mascota a adoptar
     * @return String con el mensaje de validación (vacío si es válido, error si no)
     */
    public static String validarYMensaje(Adoptante adoptante, Mascota mascota) {
        // Validación 1: Verificar que adoptante existe
        if (adoptante == null) {
            return "❌ ERROR: El adoptante no existe o no fue especificado";
        }
        
        // Validación 2: Verificar que mascota existe
        if (mascota == null) {
            return "❌ ERROR: La mascota no existe o no fue especificada";
        }
        
        // Validación 3: Verificar estado del adoptante
        String resultadoEstadoAdoptante = validarEstadoAdoptante(adoptante);
        if (!resultadoEstadoAdoptante.isEmpty()) {
            return resultadoEstadoAdoptante;
        }
        
        // Validación 4: Verificar estado de la mascota
        String resultadoEstadoMascota = validarEstadoMascota(mascota);
        if (!resultadoEstadoMascota.isEmpty()) {
            return resultadoEstadoMascota;
        }
        
        // Validación 5: Verificar límite de solicitudes activas
        String resultadoSolicitudes = validarSolicitudesActivas(adoptante);
        if (!resultadoSolicitudes.isEmpty()) {
            return resultadoSolicitudes;
        }
        
        // Todas las validaciones pasaron
        return "";
    }
    
    /**
     * Valida si un adoptante puede adoptar una mascota
     * Lanza una excepción si la validación falla
     * 
     * @param adoptante Adoptante que desea adoptar
     * @param mascota Mascota a adoptar
     * @throws IllegalArgumentException Si la validación falla
     */
    public static void validarYlanzarExcepcion(Adoptante adoptante, Mascota mascota) {
        String mensaje = validarYMensaje(adoptante, mascota);
        if (!mensaje.isEmpty()) {
            throw new IllegalArgumentException(mensaje);
        }
    }
    
    /**
     * Verifica si un adoptante es elegible para adoptar
     * 
     * @param adoptante Adoptante a verificar
     * @param mascota Mascota a adoptar
     * @return true si es elegible, false en caso contrario
     */
    public static boolean esElegible(Adoptante adoptante, Mascota mascota) {
        return validarYMensaje(adoptante, mascota).isEmpty();
    }
    
    // ===== VALIDACIONES ESPECÍFICAS =====
    
    /**
     * Valida el estado del adoptante
     * 
     * Estados permitidos:
     * - VALIDADO: Puede adoptar normalmente
     * 
     * Estados no permitidos:
     * - REGISTRADO: Aún no ha sido validado por un administrador
     * - RECHAZADO: Ha sido rechazado y no puede adoptar
     * - SUSPENDIDO: Ha sido suspendido temporalmente
     * 
     * @param adoptante Adoptante a validar
     * @return Mensaje de error vacío si es válido
     */
    private static String validarEstadoAdoptante(Adoptante adoptante) {
        if (adoptante.getEstado() == null) {
            return "❌ ERROR: El estado del adoptante no está definido";
        }
        
        String estado = adoptante.getEstado().toString();
        
        // Verificar si el estado permite adoptar
        if (estado.equals("REGISTRADO")) {
            return "⚠️ RECHAZADO: El adoptante aún no ha sido validado por un administrador. " +
                   "Estado actual: REGISTRADO. Debe completar el proceso de validación.";
        } 
        else if (estado.equals("RECHAZADO")) {
            return "❌ RECHAZADO: El adoptante ha sido rechazado y no puede adoptar. " +
                   "Por favor, contacte con los administradores para más información.";
        } 
        else if (estado.equals("SUSPENDIDO")) {
            return "⚠️ RECHAZADO: El adoptante está suspendido temporalmente. " +
                   "No puede realizar nuevas solicitudes de adopción en este momento.";
        } 
        else if (estado.equals("VALIDADO")) {
            // Estado permitido
            return "";
        } 
        else {
            return "❌ ERROR: Estado del adoptante desconocido: " + estado;
        }
    }
    
    /**
     * Valida el estado de la mascota
     * 
     * Estados permitidos:
     * - DISPONIBLE: Puede ser adoptada
     * 
     * Estados no permitidos:
     * - RESERVADA: Tiene una solicitud en evaluación
     * - ADOPTADA: Ya ha sido adoptada
     * 
     * @param mascota Mascota a validar
     * @return Mensaje de error vacío si es válido
     */
    private static String validarEstadoMascota(Mascota mascota) {
        if (mascota.getEstado() == null) {
            return "❌ ERROR: El estado de la mascota no está definido";
        }
        
        String estado = mascota.getEstado().toString();
        String nombreMascota = mascota.getNombre() != null ? mascota.getNombre() : "Sin nombre";
        
        // Verificar si la mascota puede ser adoptada
        if (estado.equals("DISPONIBLE")) {
            // Estado permitido
            return "";
        } 
        else if (estado.equals("RESERVADA")) {
            return "⚠️ RECHAZADO: La mascota '" + nombreMascota + "' está reservada. " +
                   "Hay una solicitud de adopción en evaluación. Espere a que se resuelva.";
        } 
        else if (estado.equals("ADOPTADA")) {
            return "❌ RECHAZADO: La mascota '" + nombreMascota + "' ya ha sido adoptada. " +
                   "No está disponible para nuevas adopciones.";
        } 
        else {
            return "❌ ERROR: Estado de la mascota desconocido: " + estado;
        }
    }
    
    /**
     * Valida el número de solicitudes activas del adoptante
     * 
     * Regla: Un adoptante no puede tener más de MAX_SOLICITUDES_ACTIVAS 
     * solicitudes activas (BORRADOR, ENVIADA, EN_EVALUACION) simultáneamente
     * 
     * Estados que se consideran "activos":
     * - BORRADOR: Solicitud creada pero no enviada
     * - ENVIADA: Solicitud enviada, pendiente de evaluación
     * - EN_EVALUACION: Solicitud en proceso de evaluación
     * 
     * Estados que NO se consideran activos:
     * - APROBADA: Finalizada exitosamente
     * - RECHAZADA: Finalizada sin éxito
     * - RETIRADA: Retirada por el adoptante
     * 
     * @param adoptante Adoptante a validar
     * @return Mensaje de error vacío si es válido
     */
    private static String validarSolicitudesActivas(Adoptante adoptante) {
        if (adoptante.getSolicitudes() == null) {
            // Si no tiene solicitudes, puede adoptar
            return "";
        }
        
        // Contar solicitudes activas (no finalizadas)
        long solicitudesActivas = 0;
        for (SolicitudAdopcion solicitud : adoptante.getSolicitudes()) {
            if (solicitud.getEstado() != null) {
                String estado = solicitud.getEstado().toString();
                // Estados activos (no finalizados)
                if (estado.equals("BORRADOR") || 
                    estado.equals("ENVIADA") || 
                    estado.equals("EN_EVALUACION")) {
                    solicitudesActivas++;
                }
            }
        }
        
        // Verificar límite
        if (solicitudesActivas >= MAX_SOLICITUDES_ACTIVAS) {
            return "⚠️ RECHAZADO: El adoptante ha alcanzado el límite de solicitudes activas. " +
                   "Actualmente tiene " + solicitudesActivas + " solicitud(es) activa(s) de un máximo de " + 
                   MAX_SOLICITUDES_ACTIVAS + ". " +
                   "Espere a que se resuelvan las solicitudes anteriores antes de crear nuevas.";
        }
        
        // Validación pasada
        return "";
    }
    
    // ===== MÉTODOS DE INFORMACIÓN =====
    
    /**
     * Obtiene estadísticas de adopción del adoptante
     * 
     * @param adoptante Adoptante del cual obtener estadísticas
     * @return String con información de estadísticas
     */
    public static String obtenerEstadisticasAdoptante(Adoptante adoptante) {
        if (adoptante == null) {
            return "No hay información disponible";
        }
        
        if (adoptante.getSolicitudes() == null || adoptante.getSolicitudes().isEmpty()) {
            return "Sin historial de solicitudes";
        }
        
        long aprobadas = 0;
        long rechazadas = 0;
        long activas = 0;
        
        for (SolicitudAdopcion s : adoptante.getSolicitudes()) {
            if (s.getEstado() != null) {
                String estado = s.getEstado().toString();
                if (estado.equals("APROBADA")) {
                    aprobadas++;
                } 
                else if (estado.equals("RECHAZADA")) {
                    rechazadas++;
                } 
                else if (estado.equals("BORRADOR") || 
                         estado.equals("ENVIADA") || 
                         estado.equals("EN_EVALUACION")) {
                    activas++;
                }
            }
        }
        
        return String.format(
            "Solicitudes Aprobadas: %d | Solicitudes Rechazadas: %d | Solicitudes Activas: %d / %d",
            aprobadas,
            rechazadas,
            activas,
            MAX_SOLICITUDES_ACTIVAS
        );
    }
    
    /**
     * Obtiene el mensaje descriptivo del estado de adopción
     * 
     * @param adoptante Adoptante a evaluar
     * @param mascota Mascota a evaluar
     * @return String con descripción detallada
     */
    public static String obtenerDescripcionValidacion(Adoptante adoptante, Mascota mascota) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("═════════════════════════════════════════════\n");
        sb.append("📋 REPORTE DE VALIDACIÓN DE ADOPCIÓN\n");
        sb.append("═════════════════════════════════════════════\n\n");
        
        // Información del adoptante
        if (adoptante != null) {
            sb.append("👤 ADOPTANTE:\n");
            sb.append("  Nombre: ").append(adoptante.getNombreCompleto()).append("\n");
            sb.append("  Email: ").append(adoptante.getEmail()).append("\n");
            sb.append("  Estado: ").append(adoptante.getEstado()).append("\n");
            sb.append("  Adopciones exitosas: ").append(adoptante.getAdopcionesExitosas()).append("\n\n");
        }
        
        // Información de la mascota
        if (mascota != null) {
            sb.append("🐾 MASCOTA:\n");
            sb.append("  Nombre: ").append(mascota.getNombre()).append("\n");
            sb.append("  Especie: ").append(mascota.getEspecie()).append("\n");
            sb.append("  Raza: ").append(mascota.getRaza()).append("\n");
            sb.append("  Estado: ").append(mascota.getEstado()).append("\n\n");
        }
        
        // Resultado de validación
        String mensaje = validarYMensaje(adoptante, mascota);
        if (mensaje.isEmpty()) {
            sb.append("✅ RESULTADO: VALIDACIÓN EXITOSA\n");
            sb.append("El adoptante puede proceder con la solicitud de adopción.\n");
        } else {
            sb.append("❌ RESULTADO: VALIDACIÓN FALLIDA\n");
            sb.append(mensaje).append("\n");
        }
        
        sb.append("\n═════════════════════════════════════════════\n");
        
        return sb.toString();
    }
    
    /**
     * Retorna el número máximo de solicitudes activas permitidas
     * 
     * @return Número máximo de solicitudes activas
     */
    public static int getMaxSolicitudesActivas() {
        return MAX_SOLICITUDES_ACTIVAS;
    }
    
    /**
     * Calcula cuántas solicitudes activas más puede hacer un adoptante
     * 
     * @param adoptante Adoptante a verificar
     * @return Número de solicitudes que aún puede hacer
     */
    public static int calcularSolicitudesDisponibles(Adoptante adoptante) {
        if (adoptante == null || adoptante.getSolicitudes() == null) {
            return MAX_SOLICITUDES_ACTIVAS;
        }
        
        long activas = 0;
        for (SolicitudAdopcion s : adoptante.getSolicitudes()) {
            if (s.getEstado() != null) {
                String estado = s.getEstado().toString();
                if (estado.equals("BORRADOR") || 
                    estado.equals("ENVIADA") || 
                    estado.equals("EN_EVALUACION")) {
                    activas++;
                }
            }
        }
        
        return (int) (MAX_SOLICITUDES_ACTIVAS - activas);
    }
}