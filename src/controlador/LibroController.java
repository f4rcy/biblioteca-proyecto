package controlador;

import modelo.Libro;
import modelo.LibroDAO;
import util.Validador;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLADOR de libros (formulario FrmLibros).
 * Los combos de autor y categoría entregan el ID seleccionado (0 o menos = nada seleccionado).
 * Los métodos que modifican devuelven null si todo salió bien, o el mensaje de error.
 */
public class LibroController {

    private final LibroDAO dao = new LibroDAO();
    private String ultimoError;

    public String getUltimoError() {
        return ultimoError;
    }

    public String guardar(String isbn, String titulo, int idAutor, int idCategoria, String totalTxt) {
        String error = validar(isbn, titulo, idAutor, idCategoria, totalTxt);
        if (error != null) return error;
        try {
            if (dao.buscarPorIsbn(isbn.trim()) != null) {
                return "Ya existe un libro con ese ISBN.";
            }
            int total = Validador.aEntero(totalTxt);
            Libro l = armar(0, isbn, titulo, idAutor, idCategoria, total);
            l.setEjemplaresDisponibles(total); // un libro nuevo empieza con todos sus ejemplares disponibles
            dao.insertar(l);
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String actualizar(int id, String isbn, String titulo, int idAutor, int idCategoria, String totalTxt) {
        if (id <= 0) return "Seleccione un libro de la tabla.";
        String error = validar(isbn, titulo, idAutor, idCategoria, totalTxt);
        if (error != null) return error;
        try {
            Libro actual = dao.buscarPorId(id);
            if (actual == null) return "El libro ya no existe.";

            Libro otro = dao.buscarPorIsbn(isbn.trim());
            if (otro != null && otro.getId() != id) {
                return "Ese ISBN ya pertenece a otro libro.";
            }

            // Si cambia el total, los disponibles se ajustan según lo que está prestado.
            int nuevoTotal = Validador.aEntero(totalTxt);
            int prestados = actual.getEjemplaresTotal() - actual.getEjemplaresDisponibles();
            if (nuevoTotal < prestados) {
                return "No puede haber menos ejemplares (" + nuevoTotal
                        + ") que los que están prestados (" + prestados + ").";
            }
            Libro l = armar(id, isbn, titulo, idAutor, idCategoria, nuevoTotal);
            l.setEjemplaresDisponibles(nuevoTotal - prestados);
            dao.actualizar(l);
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public String eliminar(int id) {
        if (id <= 0) return "Seleccione un libro de la tabla.";
        try {
            dao.eliminar(id); // si tiene préstamos, MySQL lo rechaza y mensajeSQL lo explica
            return null;
        } catch (SQLException e) {
            return Validador.mensajeSQL(e);
        }
    }

    public List<Libro> listar() {
        ultimoError = null;
        try {
            return dao.listar();
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    /**
     * Busca libros. criterio: "titulo", "autor" o "categoria".
     * Si el texto está vacío devuelve todos.
     */
    public List<Libro> buscar(String texto, String criterio) {
        if (Validador.vacio(texto)) return listar();
        if (!"titulo".equals(criterio) && !"autor".equals(criterio) && !"categoria".equals(criterio)) {
            criterio = "titulo";
        }
        ultimoError = null;
        try {
            return dao.buscar(texto.trim(), criterio);
        } catch (SQLException e) {
            ultimoError = Validador.mensajeSQL(e);
            return new ArrayList<>();
        }
    }

    // ---------- privados ----------

    private String validar(String isbn, String titulo, int idAutor, int idCategoria, String totalTxt) {
        if (!Validador.isbnValido(isbn)) return "El ISBN debe tener solo números y guiones (10 a 20 caracteres).";
        if (!Validador.textoValido(titulo, 150)) return "El título es obligatorio (máximo 150 caracteres).";
        if (idAutor <= 0) return "Seleccione un autor.";
        if (idCategoria <= 0) return "Seleccione una categoría.";
        if (!Validador.enteroPositivo(totalTxt)) return "Los ejemplares deben ser un número entero mayor que 0.";
        return null;
    }

    private Libro armar(int id, String isbn, String titulo, int idAutor, int idCategoria, int total) {
        Libro l = new Libro();
        l.setId(id);
        l.setIsbn(isbn.trim());
        l.setTitulo(titulo.trim());
        l.setIdAutor(idAutor);
        l.setIdCategoria(idCategoria);
        l.setEjemplaresTotal(total);
        return l;
    }
}
