package controlador;

import modelo.Autor;
import modelo.AutorDAO;
import modelo.Categoria;
import modelo.CategoriaDAO;
import modelo.Opcion;
import util.Validador;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLADOR de catálogos: autores y categorías (formulario FrmCatalogos).
 * Los métodos que modifican devuelven null si salió bien, o el mensaje de error.
 */
public class CatalogoController {

    private final AutorDAO autorDAO = new AutorDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }

    // ================= AUTORES =================

    public String guardarAutor(String nombre, String nacionalidad) {
        String error = validarAutor(nombre, nacionalidad);
        if (error != null) return error;
        try {
            autorDAO.insertar(armarAutor(0, nombre, nacionalidad));
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String actualizarAutor(int id, String nombre, String nacionalidad) {
        if (id <= 0) return "Seleccione un autor de la tabla.";
        String error = validarAutor(nombre, nacionalidad);
        if (error != null) return error;
        try {
            autorDAO.actualizar(armarAutor(id, nombre, nacionalidad));
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String eliminarAutor(int id) {
        if (id <= 0) return "Seleccione un autor de la tabla.";
        try {
            autorDAO.eliminar(id); // si tiene libros, MySQL lo rechaza
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public List<Autor> listarAutores() {
        ultimoError = null;
        try {
            return autorDAO.listar();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /** Para llenar el combo de autores en FrmLibros. */
    public List<Opcion> opcionesAutores() {
        ultimoError = null;
        try {
            return autorDAO.listarOpciones();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    // ================= CATEGORÍAS =================

    public String guardarCategoria(String nombre) {
        if (!Validador.textoValido(nombre, 60)) return "El nombre de la categoría es obligatorio (máximo 60 caracteres).";
        try {
            categoriaDAO.insertar(armarCategoria(0, nombre));
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String actualizarCategoria(int id, String nombre) {
        if (id <= 0) return "Seleccione una categoría de la tabla.";
        if (!Validador.textoValido(nombre, 60)) return "El nombre de la categoría es obligatorio (máximo 60 caracteres).";
        try {
            categoriaDAO.actualizar(armarCategoria(id, nombre));
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String eliminarCategoria(int id) {
        if (id <= 0) return "Seleccione una categoría de la tabla.";
        try {
            categoriaDAO.eliminar(id); // si tiene libros, MySQL lo rechaza
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public List<Categoria> listarCategorias() {
        ultimoError = null;
        try {
            return categoriaDAO.listar();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /** Para llenar el combo de categorías en FrmLibros. */
    public List<Opcion> opcionesCategorias() {
        ultimoError = null;
        try {
            return categoriaDAO.listarOpciones();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    // ---------- privados ----------

    private String validarAutor(String nombre, String nacionalidad) {
        if (!Validador.textoValido(nombre, 100)) return "El nombre del autor es obligatorio (máximo 100 caracteres).";
        if (nacionalidad != null && nacionalidad.trim().length() > 50) return "La nacionalidad no puede pasar de 50 caracteres.";
        return null;
    }

    private Autor armarAutor(int id, String nombre, String nacionalidad) {
        Autor a = new Autor();
        a.setId(id);
        a.setNombre(nombre.trim());
        a.setNacionalidad(Validador.vacio(nacionalidad) ? null : nacionalidad.trim());
        return a;
    }

    private Categoria armarCategoria(int id, String nombre) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre.trim());
        return c;
    }
}
