package controlador;

import vista.FrmCatalogos;
import vista.FrmConsultas;
import vista.FrmDevolucion;
import vista.FrmEstudiantes;
import vista.FrmLibros;
import vista.FrmPrestamo;

import javax.swing.JOptionPane;

/**
 * CONTROLADOR del menú principal (FrmPrincipal).
 * Cada botón del menú llama a uno de estos métodos para abrir su formulario.
 */
public class PrincipalController {

    public void abrirLibros() {
        new FrmLibros().setVisible(true);
    }

    public void abrirEstudiantes() {
        new FrmEstudiantes().setVisible(true);
    }

    public void abrirCatalogos() {
        new FrmCatalogos().setVisible(true);
    }

    public void abrirPrestamo() {
        new FrmPrestamo().setVisible(true);
    }

    public void abrirDevolucion() {
        new FrmDevolucion().setVisible(true);
    }

    public void abrirConsultas() {
        new FrmConsultas().setVisible(true);
    }

    /** Pregunta antes de cerrar la aplicación. */
    public void salir() {
        int r = JOptionPane.showConfirmDialog(null, "¿Desea salir del sistema?",
                "Salir", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
