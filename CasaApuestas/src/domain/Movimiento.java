package domain;

public class Movimiento {

	private final int id;
	private final String seccion;
	private final String actividad;
	private final double cuota;
	private final double importe;
	private final double retornoPotencial;
	private final double retornoObtenido;
	private final String resultado;
	private final String fecha;

	public Movimiento(int id, String seccion, String actividad, double cuota, double importe, double retornoPotencial,
			double retornoObtenido, String resultado, String fecha) {
		this.id = id;
		this.seccion = seccion;
		this.actividad = actividad;
		this.cuota = cuota;
		this.importe = importe;
		this.retornoPotencial = retornoPotencial;
		this.retornoObtenido = retornoObtenido;
		this.resultado = resultado;
		this.fecha = fecha;
	}

	public int obtenerId() {
		return id;
	}

	public String obtenerSeccion() {
		return seccion;
	}

	public String obtenerActividad() {
		return actividad;
	}

	public double obtenerCuota() {
		return cuota;
	}

	public double obtenerImporte() {
		return importe;
	}

	public double obtenerRetornoPotencial() {
		return retornoPotencial;
	}

	public double obtenerRetornoObtenido() {
		return retornoObtenido;
	}

	public String obtenerResultado() {
		return resultado;
	}

	public String obtenerFecha() {
		return fecha;
	}

}