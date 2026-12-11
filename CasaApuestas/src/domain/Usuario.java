package domain;

public class Usuario {

	private final int id;
	private final String nombreUsuario;
	private final int longitudContraseña;
	private int seleccionesDeportivasAñadidas;
	private int tiradasDeSlots;
	private double saldo;

	public Usuario(String nombreUsuario, int longitudContraseña) {
		this(0, nombreUsuario, longitudContraseña, 100.0);
	}

	public Usuario(int id, String nombreUsuario, int longitudContraseña, double saldo) {
		if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre de usuario no puede estar vacío.");
		}
		if (longitudContraseña <= 0) {
			throw new IllegalArgumentException("La contraseña debe tener al menos un carácter.");
		}
		if (!Double.isFinite(saldo) || saldo < 0.0) {
			throw new IllegalArgumentException("El saldo no puede ser negativo.");
		}
		this.id = id;
		this.nombreUsuario = nombreUsuario.trim();
		this.longitudContraseña = longitudContraseña;
		this.seleccionesDeportivasAñadidas = 0;
		this.tiradasDeSlots = 0;
		this.saldo = saldo;
	}

	public int obtenerId() {
		return id;
	}

	public String obtenerNombreUsuario() {
		return nombreUsuario;
	}

	public int obtenerLongitudContraseña() {
		return longitudContraseña;
	}

	public double obtenerSaldo() {
		return saldo;
	}

	public void actualizarSaldo(double saldo) {
		if (!Double.isFinite(saldo) || saldo < 0.0) {
			throw new IllegalArgumentException("El saldo no puede ser negativo.");
		}
		this.saldo = saldo;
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