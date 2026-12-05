package com.uniajc.vista;

import java.sql.SQLException;
import java.util.regex.Pattern;

final class MensajesUsuario {
    private static final Pattern REFERENCIAS_AL_FINAL = Pattern.compile(
            "\\s+(?:RF|RNF?)-\\d+(?:\\s*/\\s*(?:RF|RNF?)-\\d+)*\\s*$",
            Pattern.CASE_INSENSITIVE);

    private MensajesUsuario() {}

    static String error(Exception error) {
        if (error instanceof NumberFormatException) {
            return "Ingresa un número válido.";
        }
        Class<?> tipo = error.getClass();
        if ((tipo == IllegalArgumentException.class || tipo == IllegalStateException.class
                || tipo == SecurityException.class
                || (tipo == SQLException.class && ((SQLException) error).getSQLState() == null))
                && error.getMessage() != null && !error.getMessage().isBlank()) {
            return error.getMessage();
        }
        return "No se pudo completar la operación. Inténtalo de nuevo.";
    }

    static String observacionKardex(String texto) {
        // Las autorizaciones automáticas antiguas incluyen referencias del proyecto.
        return texto == null ? "" : REFERENCIAS_AL_FINAL.matcher(texto).replaceFirst("");
    }
}
