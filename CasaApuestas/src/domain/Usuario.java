package domain;

public class Usuario {

    private final String nombreUsuario;
    private final int longitudContraseña;
    private int seleccionesDeportivasAñadidas;
    private int tiradasDeSlots;

    public Usuario(String nombreUsuario, int longitudContraseña) {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío.");
        }
        if (longitudContraseña <= 0) {
            throw new IllegalArgumentException("La contraseña debe tener al menos un carácter.");
        }
        this.nombreUsuario = nombreUsuario.trim();
        this.longitudContraseña = longitudContraseña;
        this.seleccionesDeportivasAñadidas = 0;
        this.tiradasDeSlots = 0;
    }

    public String obtenerNombreUsuario() {
        return nombreUsuario;
    }

    public int obtenerLongitudContraseña() {
        return longitudContraseña;
    }

    public void registrarSeleccionDeportiva() {
        seleccionesDeportivasAñadidas++;
    }

    public int obtenerSeleccionesDeportivasAñadidas() {
        return seleccionesDeportivasAñadidas;
    }

    public void registrarTiradaSlots() {
        tiradasDeSlots++;
    }

    public int obtenerTiradasDeSlots() {
        return tiradasDeSlots;
    }
    
}
