package main;

import javax.swing.SwingUtilities;

import domain.Usuario;
import gui.Menu;
import gui.InicioSesion;

public class Aplicacion {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InicioSesion dialogoInicioSesion = new InicioSesion(null);
            dialogoInicioSesion.setVisible(true);

            Usuario usuarioAutenticado = dialogoInicioSesion.obtenerUsuarioAutenticado();
            if (usuarioAutenticado != null) {
                Menu menuPrincipal = new Menu(usuarioAutenticado);
                menuPrincipal.setVisible(true);
            }
        });
    }
    
}
