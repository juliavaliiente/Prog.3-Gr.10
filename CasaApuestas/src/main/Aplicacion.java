package main;

import java.awt.Window;
import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import db.GestorBaseDatos;
import domain.Usuario;
import gui.InicioSesion;
import gui.Menu;

public class Aplicacion {

	public static void main(String[] args) {
		try {
			GestorBaseDatos.inicializarBaseDatos();
		} catch (SQLException excepcion) {
			SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, excepcion.getMessage(),
					"Error al iniciar la base de datos", JOptionPane.ERROR_MESSAGE));
			return;
		}
		SwingUtilities.invokeLater(Aplicacion::mostrarInicioSesion);
	}

	public static void mostrarInicioSesion() {
		InicioSesion dialogoInicioSesion = new InicioSesion(null);
		dialogoInicioSesion.setVisible(true);

		Usuario usuarioAutenticado = dialogoInicioSesion.obtenerUsuarioAutenticado();
		if (usuarioAutenticado != null) {
			Menu menuPrincipal = new Menu(usuarioAutenticado);
			menuPrincipal.setVisible(true);
		}
	}

	public static void cerrarSesion() {
		for (Window ventana : Window.getWindows()) {
			if (ventana.isDisplayable()) {
				ventana.dispose();
			}
		}
		mostrarInicioSesion();
	}

}