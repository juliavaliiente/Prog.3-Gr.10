package domain;

public class MercadoPartidos {

    private final String deporte;
    private final String evento;
    private final String[] selecciones;
    private final double[] cuota;

    public MercadoPartidos(String deporte, String evento, String[] selecciones, double[] cuota) {
        if (deporte == null || deporte.trim().isEmpty()
                || evento == null || evento.trim().isEmpty()
                || selecciones == null || cuota == null
                || selecciones.length != cuota.length
                || (cuota.length != 2 && cuota.length != 3)) {
            throw new IllegalArgumentException("Los datos del mercado deportivo no son válidos.");
        }

        for (int indice = 0; indice < cuota.length; indice++) {
            if (selecciones[indice] == null || selecciones[indice].trim().isEmpty()
                    || !Double.isFinite(cuota[indice]) || cuota[indice] <= 1.0) {
                throw new IllegalArgumentException("Las selecciones o cuotas no son válidas.");
            }
        }

        this.deporte = deporte;
        this.evento = evento;
        this.selecciones = selecciones.clone();
        this.cuota = cuota.clone();
    }

    public String obtenerDeporte() {
        return deporte;
    }

    public String obtenerEvento() {
        return evento;
    }

    public int obtenerNumeroSelecciones() {
        return selecciones.length;
    }

    public String obtenerSeleccion(int indice) {
        return selecciones[indice];
    }

    public double obtenerCuota(int indice) {
        return cuota[indice];
    }

    public double obtenerSumaProbabilidades() {
        double suma = 0.0;
        for (double cuotaActual : cuota) {
            suma += 1.0 / cuotaActual;
        }
        return suma;
    }

    public double obtenerMargenMercado() {
        return obtenerSumaProbabilidades() - 1.0;
    }
    
}
