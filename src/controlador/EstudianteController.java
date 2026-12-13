package controlador;

import modelo.Estudiante;
import modelo.EstudianteDAO;
import util.Validador;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLADOR de estudiantes.
 * Recibe lo que escribió el usuario (desde FrmEstudiantes), lo valida y,
 * si todo está bien, le pide al DAO que lo guarde. No tiene SQL ni Swing.
 *
 * Convención: los métodos que guardan/editan/eliminan devuelven
 *   null  -> todo salió bien
 *   texto -> mensaje de error para mostrar al usuario
 */
public class EstudianteController {

    public static final String[] ESTADOS = {"activo", "sancionado", "inactivo"};

    private final EstudianteDAO dao = new EstudianteDAO();
    private String ultimoError; // si una lista viene vacía por error, aquí está el motivo

    public String getUltimoError() {
        return ultimoError;
    }

    public String guardar(String codigo, String nombre, String programa, String correo, String estado) {
        String error = validar(codigo, nombre, programa, correo, estado);
        if (error != null) return error;
        try {
            if (dao.buscarPorCodigo(codigo.trim()) != null) {
                return "Ya existe un estudiante con ese código.";
            }
            dao.insertar(armar(0, codigo, nombre, programa, correo, estado));
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String actualizar(int id, String codigo, String nombre, String programa, String correo, String estado) {
        if (id <= 0) return "Seleccione un estudiante de la tabla.";
        String error = validar(codigo, nombre, programa, correo, estado);
        if (error != null) return error;
        try {
            Estudiante otro = dao.buscarPorCodigo(codigo.trim());
            if (otro != null && otro.getId() != id) {
                return "Ese código ya pertenece a otro estudiante.";
            }
            dao.actualizar(armar(id, codigo, nombre, programa, correo, estado));
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String eliminar(int id) {
        if (id <= 0) return "Seleccione un estudiante de la tabla.";
        try {
            dao.eliminar(id);
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public List<Estudiante> listar() {
        ultimoError = null;
        try {
            return dao.listar();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /** Busca por código o nombre. Si el texto está vacío devuelve todos. */
    public List<Estudiante> buscar(String texto) {
        if (Validador.vacio(texto)) return listar();
        ultimoError = null;
        try {
            return dao.buscar(texto.trim());
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    // ---------- privados ----------

    private String validar(String codigo, String nombre, String programa, String correo, String estado) {
        if (!Validador.codigoValido(codigo)) return "El código debe tener entre 4 y 20 letras o números.";
        if (!Validador.textoValido(nombre, 100)) return "El nombre es obligatorio (máximo 100 caracteres).";
        if (!Validador.textoValido(programa, 100)) return "El programa es obligatorio (máximo 100 caracteres).";
        if (!Validador.correoValido(correo)) return "El correo no es válido (ejemplo: nombre@correo.com).";
        if (!esEstadoValido(estado)) return "El estado debe ser activo, sancionado o inactivo.";
        return null;
    }

    private boolean esEstadoValido(String estado) {
        for (String e : ESTADOS) {
            if (e.equals(estado)) return true;
        }
        return false;
    }

    private Estudiante armar(int id, String codigo, String nombre, String programa, String correo, String estado) {
        Estudiante e = new Estudiante();
        e.setId(id);
        e.setCodigo(codigo.trim());
        e.setNombre(nombre.trim());
        e.setPrograma(programa.trim());
        e.setCorreo(correo.trim());
        e.setEstado(estado);
        return e;
    }
}
