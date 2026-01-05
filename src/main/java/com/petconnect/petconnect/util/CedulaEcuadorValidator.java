package com.petconnect.petconnect.util;

public class CedulaEcuadorValidator {

    public static boolean validarCedula(String cedula) {
        if (cedula == null || cedula.trim().isEmpty()) {
            return false;
        }
        
        // Eliminar espacios y caracteres no numericos
        String cedulaLimpia = cedula.trim().replaceAll("[^0-9]", "");
        
        // Validar que tenga exactamente 10 digitos numericos
        if (!cedulaLimpia.matches("\\d{10}")) {
            return false;
        }

        // Extraer provincia (primeros dos digitos)
        int provincia = Integer.parseInt(cedulaLimpia.substring(0, 2));
        if (provincia < 1 || provincia > 24) {
            return false; // Provincia invalida
        }

        // El tercer digito debe ser menor a 6 para personas naturales
        int tercerDigito = Character.getNumericValue(cedulaLimpia.charAt(2));
        if (tercerDigito >= 6) {
            return false;
        }

        // Algoritmo de validacion (modulo 10)
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int digito = Character.getNumericValue(cedulaLimpia.charAt(i));
            if (i % 2 == 0) { // posiciones impares (0,2,4,6,8)
                digito *= 2;
                if (digito > 9) {
                    digito -= 9;
                }
            }
            suma += digito;
        }

        int digitoVerificadorCalculado = (10 - (suma % 10)) % 10;
        int digitoVerificadorReal = Character.getNumericValue(cedulaLimpia.charAt(9));

        return digitoVerificadorCalculado == digitoVerificadorReal;
    }
    
    public static String formatearCedula(String cedula) {
        if (cedula == null || cedula.length() != 10) {
            return cedula;
        }
        return cedula.substring(0, 9) + "-" + cedula.charAt(9);
    }
    
    public static String obtenerProvincia(String cedula) {
        if (cedula == null || cedula.length() < 2) {
            return "Desconocida";
        }
        
        int codigoProvincia = Integer.parseInt(cedula.substring(0, 2));
        
        switch(codigoProvincia) {
            case 1: return "Azuay";
            case 2: return "Bolivar";
            case 3: return "Cañar";
            case 4: return "Carchi";
            case 5: return "Cotopaxi";
            case 6: return "Chimborazo";
            case 7: return "El Oro";
            case 8: return "Esmeraldas";
            case 9: return "Guayas";
            case 10: return "Imbabura";
            case 11: return "Loja";
            case 12: return "Los Ríos";
            case 13: return "Manabí";
            case 14: return "Morona Santiago";
            case 15: return "Napo";
            case 16: return "Pastaza";
            case 17: return "Pichincha";
            case 18: return "Tungurahua";
            case 19: return "Zamora Chinchipe";
            case 20: return "Galápagos";
            case 21: return "Sucumbíos";
            case 22: return "Orellana";
            case 23: return "Santo Domingo de los Tsáchilas";
            case 24: return "Santa Elena";
            default: return "Desconocida";
        }
    }
}