package domain;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class RepertorioDeportivo {

	private static final String[] EQUIPOS_FUTBOL = { "Athletic Club", "Real Sociedad", "Real Madrid", "FC Barcelona",
			"Atlético de Madrid", "Villarreal", "Real Betis", "Sevilla FC", "Valencia CF", "Girona FC", "Arsenal FC",
			"Liverpool FC" };

	private static final String[] TENISTAS_ATP = { "Carlos Alcaraz", "Jannik Sinner", "Novak Djokovic",
			"Daniil Medvedev", "Alexander Zverev", "Taylor Fritz", "Casper Ruud", "Lorenzo Musetti" };

	private static final String[] TENISTAS_WTA = { "Aryna Sabalenka", "Iga Swiatek", "Coco Gauff", "Elena Rybakina",
			"Paula Badosa", "Jessica Pegula", "Jasmine Paolini", "Qinwen Zheng" };

	private static final double MARGEN_MERCADO = 1.05;
	private static final Random ALEATORIO = new Random();

	private RepertorioDeportivo() {
	}

	public static String obtenerNombreImagenParticipante(String deporte, String participante) {
		if (deporte == null || participante == null) {
			return "";
		}

		String prefijo = "Fútbol".equals(deporte) ? "equipo_" : "avatar_";
		String nombreNormalizado = Normalizer.normalize(participante, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
				.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
		return prefijo + nombreNormalizado + ".png";
	}

	public static List<MercadoPartidos> crearMercadosAleatorios() {
		List<MercadoPartidos> mercados = new ArrayList<>();

		List<String> equipos = barajarCopia(EQUIPOS_FUTBOL);
		for (int indice = 0; indice < 8; indice += 2) {
			mercados.add(crearMercadoFutbol(equipos.get(indice), equipos.get(indice + 1)));
		}

		List<String> jugadoresAtp = barajarCopia(TENISTAS_ATP);
		mercados.add(crearMercadoTenis(jugadoresAtp.get(0), jugadoresAtp.get(1)));

		List<String> jugadorasWta = barajarCopia(TENISTAS_WTA);
		mercados.add(crearMercadoTenis(jugadorasWta.get(0), jugadorasWta.get(1)));

		return mercados;
	}

	private static List<String> barajarCopia(String[] repertorio) {
		List<String> elementos = new ArrayList<>(Arrays.asList(repertorio));
		Collections.shuffle(elementos, ALEATORIO);
		return elementos;
	}

	private static MercadoPartidos crearMercadoFutbol(String equipoLocal, String equipoVisitante) {
		double[] pesos = { numeroAleatorioEntre(0.70, 1.30), numeroAleatorioEntre(0.70, 1.30),
				numeroAleatorioEntre(0.70, 1.30) };
		return new MercadoPartidos("Fútbol", equipoLocal + " - " + equipoVisitante, new String[] { "1", "X", "2" },
				calcularCuotasConMargen(pesos));
	}

	private static MercadoPartidos crearMercadoTenis(String jugadorUno, String jugadorDos) {
		double probabilidadPrimerJugador = numeroAleatorioEntre(0.38, 0.62);
		double[] probabilidades = { probabilidadPrimerJugador, 1.0 - probabilidadPrimerJugador };
		return new MercadoPartidos("Tenis", jugadorUno + " - " + jugadorDos, new String[] { "1", "2" },
				calcularCuotasConMargen(probabilidades));
	}

	private static double[] calcularCuotasConMargen(double[] probabilidadesBase) {
		double sumaProbabilidades = 0.0;
		for (double probabilidad : probabilidadesBase) {
			sumaProbabilidades += probabilidad;
		}

		double[] cuotas = new double[probabilidadesBase.length];
		for (int indice = 0; indice < probabilidadesBase.length; indice++) {
			double probabilidadNormalizada = probabilidadesBase[indice] / sumaProbabilidades;
			cuotas[indice] = redondearDosDecimales(1.0 / (probabilidadNormalizada * MARGEN_MERCADO));
		}
		return cuotas;
	}

	private static double numeroAleatorioEntre(double minimo, double maximo) {
		return minimo + ALEATORIO.nextDouble() * (maximo - minimo);
	}

	private static double redondearDosDecimales(double valor) {
		return Math.round(valor * 100.0) / 100.0;
	}

}