package controlador;

import modelo.ConsultaDAO;
import modelo.LibroPrestado;
import util.Validador;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLADOR de consultas (formulario FrmConsultas).
 * Solo pide datos al ConsultaDAO, que a su vez usa las vistas SQL
 * (v_libros_prestados, v_prestamos_vencidos, v_historial_estudiante, v_libros_mas_prestados).
 */
public class ConsultaController {

    private final ConsultaDAO dao = new ConsultaDAO();
    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }

    /** Libros prestados y quién los tiene. */
    public List<LibroPrestado> prestados() {
        ultimoError = null;
        try {
            return dao.listarPrestados();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /** Préstamos con la fecha límite vencida. */
    public List<LibroPrestado> vencidos() {
        ultimoError = null;
        try {
            return dao.listarVencidos();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /**
     * Historial de un estudiante. Cada fila: {codigo, estudiante, titulo,
     * fecha_prestamo, fecha_limite, fecha_devolucion}.
     */
    public List<Object[]> historial(String codigo) {
        if (Validador.vacio(codigo)) {
            ultimoError = "Ingrese el código del estudiante.";
            return new ArrayList<>();
        }
        ultimoError = null;
        try {
            return dao.historialPorEstudiante(codigo.trim());
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /** Ranking de libros más prestados. Cada fila: {id, titulo, veces_prestado}. */
    public List<Object[]> masPrestados() {
        ultimoError = null;
        try {
            return dao.masPrestados();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }
}
