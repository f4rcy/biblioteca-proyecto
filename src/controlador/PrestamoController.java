package controlador;

import modelo.ConsultaDAO;
import modelo.Estudiante;
import modelo.EstudianteDAO;
import modelo.Libro;
import modelo.LibroDAO;
import modelo.LibroPrestado;
import modelo.PrestamoDAO;
import util.Validador;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * CONTROLADOR de préstamos (formulario FrmPrestamo).
 * Aquí viven las reglas del negocio:
 *   - el estudiante debe existir y estar activo
 *   - no puede tener libros vencidos
 *   - máximo MAX_LIBROS_PENDIENTES libros sin devolver a la vez
 *   - cada libro debe tener ejemplares disponibles
 * Si todo está bien, el DAO registra el préstamo en una transacción
 * (inserta préstamo + detalle y descuenta los ejemplares).
 */
public class PrestamoController {

    /** Máximo de libros que un estudiante puede tener sin devolver (acordado con el grupo). */
    public static final int MAX_LIBROS_PENDIENTES = 3;
    /** Días que dura un préstamo (acordado con el grupo). */
    public static final int DIAS_PRESTAMO = 7;

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final EstudianteDAO estudianteDAO = new EstudianteDAO();
    private final LibroDAO libroDAO = new LibroDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }

    /** Para mostrar el nombre del estudiante al escribir su código. Devuelve null si no existe. */
    public Estudiante buscarEstudiante(String codigo) {
        if (Validador.vacio(codigo)) return null;
        ultimoError = null;
        try {
            return estudianteDAO.buscarPorCodigo(codigo.trim());
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return null;
        }
    }

    /** Libros con al menos un ejemplar disponible, para elegir en el formulario. */
    public List<Libro> librosDisponibles() {
        ultimoError = null;
        try {
            return libroDAO.listarDisponibles();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /**
     * Registra un préstamo de uno o varios libros.
     * @return null si salió bien, o el mensaje de error
     */
    public String registrar(String codigoEstudiante, List<Integer> idsLibros) {
        if (Validador.vacio(codigoEstudiante)) return "Ingrese el código del estudiante.";
        if (idsLibros == null || idsLibros.isEmpty()) return "Seleccione al menos un libro.";

        Set<Integer> unicos = new LinkedHashSet<>(idsLibros);
        if (unicos.size() != idsLibros.size()) return "Hay un libro repetido en el préstamo.";

        try {
            Estudiante est = estudianteDAO.buscarPorCodigo(codigoEstudiante.trim());
            if (est == null) return "No existe un estudiante con ese código.";
            if (!"activo".equals(est.getEstado())) {
                return "El estudiante está " + est.getEstado() + " y no puede pedir libros.";
            }

            // Regla: no prestar a quien tiene libros vencidos
            for (LibroPrestado lp : consultaDAO.listarVencidos()) {
                if (lp.getIdEstudiante() == est.getId()) {
                    return "El estudiante tiene libros vencidos sin devolver (\"" + lp.getTitulo() + "\").";
                }
            }

            // Regla: límite de libros sin devolver
            int pendientes = prestamoDAO.contarLibrosPendientes(est.getId());
            if (pendientes + unicos.size() > MAX_LIBROS_PENDIENTES) {
                return "Límite superado: el estudiante ya tiene " + pendientes
                        + " libro(s) sin devolver y el máximo es " + MAX_LIBROS_PENDIENTES + ".";
            }

            // Regla: cada libro debe existir y tener ejemplares
            for (int idLibro : unicos) {
                Libro l = libroDAO.buscarPorId(idLibro);
                if (l == null) return "Uno de los libros seleccionados ya no existe.";
                if (l.getEjemplaresDisponibles() <= 0) {
                    return "No hay ejemplares disponibles de \"" + l.getTitulo() + "\".";
                }
            }

            LocalDate hoy = LocalDate.now();
            LocalDate limite = hoy.plusDays(DIAS_PRESTAMO);
            if (!Validador.fechasCoherentes(hoy, limite)) return "Las fechas del préstamo no son coherentes.";

            prestamoDAO.registrarPrestamo(est.getId(), new ArrayList<>(unicos), hoy, limite);
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }
}
