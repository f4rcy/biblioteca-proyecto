package controlador;

import modelo.ConsultaDAO;
import modelo.LibroPrestado;
import modelo.PrestamoDAO;
import util.Validador;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLADOR de devoluciones (formulario FrmDevolucion).
 * Flujo: el usuario escribe el código del estudiante, se muestran sus libros pendientes
 * y elige cuál devuelve. El DAO marca la devolución, suma el ejemplar y,
 * si ya no quedan libros pendientes en ese préstamo, lo pasa a 'finalizado'.
 */
public class DevolucionController {

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }

    /** Libros que el estudiante todavía no ha devuelto. */
    public List<LibroPrestado> prestadosPorEstudiante(String codigo) {
        List<LibroPrestado> resultado = new ArrayList<>();
        if (Validador.vacio(codigo)) return resultado;
        ultimoError = null;
        try {
            for (LibroPrestado lp : consultaDAO.listarPrestados()) {
                if (codigo.trim().equalsIgnoreCase(lp.getCodigo())) {
                    resultado.add(lp);
                }
            }
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
        }
        return resultado;
    }

    /**
     * Registra la devolución de un libro.
     * @param idDetalle id de detalle_prestamo (viene en LibroPrestado.getIdDetalle())
     * @return null si salió bien, o el mensaje de error
     */
    public String devolver(int idDetalle) {
        if (idDetalle <= 0) return "Seleccione el libro que se devuelve.";
        try {
            boolean sigueEnPrestamo = false;
            for (LibroPrestado lp : consultaDAO.listarPrestados()) {
                if (lp.getIdDetalle() == idDetalle) {
                    sigueEnPrestamo = true;
                    break;
                }
            }
            if (!sigueEnPrestamo) return "Ese libro ya fue devuelto.";

            prestamoDAO.registrarDevolucion(idDetalle, LocalDate.now());
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }
}
