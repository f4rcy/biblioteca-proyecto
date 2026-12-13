package util;

import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Validaciones reutilizables. Todos los controladores las usan
 * para revisar lo que llega de los formularios ANTES de tocar la base de datos.
 */
public class Validador {

    /** true si el texto es null o está en blanco. */
    public static boolean vacio(String t) {
        return t == null || t.trim().isEmpty();
    }

    /** Texto obligatorio con un largo máximo (según el tamaño de la columna en MySQL). */
    public static boolean textoValido(String t, int max) {
        return !vacio(t) && t.trim().length() <= max;
    }

    /** Correo con formato básico: algo@dominio.ext */
    public static boolean correoValido(String c) {
        return c != null && c.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

    /** Código de estudiante: 4 a 20 letras o números. */
    public static boolean codigoValido(String c) {
        return c != null && c.trim().matches("^[A-Za-z0-9]{4,20}$");
    }

    /** ISBN: solo números y guiones, entre 10 y 20 caracteres. */
    public static boolean isbnValido(String i) {
        return i != null && i.trim().matches("^[0-9-]{10,20}$");
    }

    /** Entero mayor que 0 escrito en un campo de texto. */
    public static boolean enteroPositivo(String t) {
        try {
            return Integer.parseInt(t.trim()) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /** Convierte el texto a entero (usar solo después de enteroPositivo). */
    public static int aEntero(String t) {
        return Integer.parseInt(t.trim());
    }

    /** La fecha límite no puede ser anterior a la fecha de préstamo. */
    public static boolean fechasCoherentes(LocalDate prestamo, LocalDate limite) {
        return prestamo != null && limite != null && !limite.isBefore(prestamo);
    }

    /**
     * Traduce los errores de MySQL a mensajes entendibles para el usuario.
     * 1062 = valor duplicado (UNIQUE), 1451 = tiene registros relacionados,
     * 1452 = referencia a algo que no existe.
     */
    public static String mensajeSQL(SQLException e) {
        switch (e.getErrorCode()) {
            case 1062:
                return "Ya existe un registro con ese valor (código, correo, ISBN o nombre repetido).";
            case 1451:
                return "No se puede eliminar porque tiene registros relacionados (por ejemplo, préstamos o libros).";
            case 1452:
                return "El dato relacionado (autor, categoría, estudiante o libro) no existe.";
            default:
                return "Error de base de datos: " + e.getMessage();
        }
    }
}
