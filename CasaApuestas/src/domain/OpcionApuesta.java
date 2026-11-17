package domain;

public class OpcionApuesta {

    private final String deporte;
    private final String evento;
    private final String seleccion;
    private final double cuota;

    public OpcionApuesta(String deporte, String evento, String seleccion, double cuota) {
        if (deporte == null || evento == null || seleccion == null || cuota <= 1.0) {
            throw new IllegalArgumentException("Los datos de la selección deportiva no son válidos.");
        }
        this.deporte = deporte;
        this.evento = evento;
        this.seleccion = seleccion;
        this.cuota = cuota;
    }

    public String obtenerDeporte() {
        return deporte;
    }

    public String obtenerEvento() {
        return evento;
    }

    public String obtenerSeleccion() {
        return seleccion;
    }

    public double obtenerCuota() {
        return cuota;
    }
    
}
