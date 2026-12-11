package gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FuentesImagenesDeportivas {

	private static final Map<String, String> URLS = crearFuentes();

	private FuentesImagenesDeportivas() {
	}

	private static Map<String, String> crearFuentes() {
		Map<String, String> fuentes = new LinkedHashMap<>();

		fuentes.put("equipo_athletic_club.png",
				"https://assets.football-logos.cc/logos/spain/256x256/athletic-club.e1bfba0c.png");
		fuentes.put("equipo_real_sociedad.png",
				"https://assets.football-logos.cc/logos/spain/256x256/real-sociedad.501e3b1e.png");
		fuentes.put("equipo_real_madrid.png",
				"https://assets.football-logos.cc/logos/spain/256x256/real-madrid.5ce15611.png");
		fuentes.put("equipo_fc_barcelona.png",
				"https://assets.football-logos.cc/logos/spain/256x256/barcelona.481f5fb3.png");
		fuentes.put("equipo_atletico_de_madrid.png",
				"https://assets.football-logos.cc/logos/spain/256x256/atletico-madrid.ba72e2cf.png");
		fuentes.put("equipo_villarreal.png",
				"https://assets.football-logos.cc/logos/spain/256x256/villarreal.b0313369.png");
		fuentes.put("equipo_real_betis.png",
				"https://assets.football-logos.cc/logos/spain/256x256/real-betis.96fdee2c.png");
		fuentes.put("equipo_sevilla_fc.png",
				"https://assets.football-logos.cc/logos/spain/256x256/sevilla.b741a6ce.png");
		fuentes.put("equipo_valencia_cf.png",
				"https://assets.football-logos.cc/logos/spain/256x256/valencia.f9d9eee2.png");
		fuentes.put("equipo_girona_fc.png", "https://assets.football-logos.cc/logos/spain/256x256/girona.14b919ce.png");
		fuentes.put("equipo_arsenal_fc.png",
				"https://assets.football-logos.cc/logos/england/256x256/arsenal.e5528ede.png");
		fuentes.put("equipo_liverpool_fc.png",
				"https://assets.football-logos.cc/logos/england/256x256/liverpool.99c48ae3.png");

		fuentes.put("avatar_carlos_alcaraz.png", "https://a.espncdn.com/i/headshots/tennis/players/full/3782.png");
		fuentes.put("avatar_jannik_sinner.png", "https://a.espncdn.com/i/headshots/tennis/players/full/3623.png");
		fuentes.put("avatar_novak_djokovic.png", "https://a.espncdn.com/i/headshots/tennis/players/full/296.png");
		fuentes.put("avatar_daniil_medvedev.png",
				"https://ausopen.com/sites/default/files/styles/420x/public/202301/19/dmedvedev.png?itok=jkToVGxP");
		fuentes.put("avatar_alexander_zverev.png", "https://a.espncdn.com/i/headshots/tennis/players/full/2375.png");
		fuentes.put("avatar_taylor_fritz.png", "https://a.espncdn.com/i/headshots/tennis/players/full/2946.png");
		fuentes.put("avatar_casper_ruud.png", "https://a.espncdn.com/i/headshots/tennis/players/full/2989.png");
		fuentes.put("avatar_lorenzo_musetti.png", "https://a.espncdn.com/i/headshots/tennis/players/full/3764.png");

		fuentes.put("avatar_aryna_sabalenka.png", "https://wtafiles.blob.core.windows.net/images/headshots/320760.jpg");
		fuentes.put("avatar_iga_swiatek.png", "https://wtafiles.blob.core.windows.net/images/headshots/326408.jpg");
		fuentes.put("avatar_coco_gauff.png", "https://a.espncdn.com/i/headshots/tennis/players/full/3626.png");
		fuentes.put("avatar_elena_rybakina.png", "https://wtafiles.blob.core.windows.net/images/headshots/324166.jpg");
		fuentes.put("avatar_paula_badosa.png", "https://wtafiles.blob.core.windows.net/images/headshots/320124.jpg");
		fuentes.put("avatar_jessica_pegula.png", "https://wtafiles.blob.core.windows.net/images/headshots/316956.jpg");
		fuentes.put("avatar_jasmine_paolini.png", "https://wtafiles.blob.core.windows.net/images/headshots/319280.jpg");
		fuentes.put("avatar_qinwen_zheng.png", "https://wtafiles.blob.core.windows.net/images/headshots/328120.jpg");

		return Collections.unmodifiableMap(fuentes);
	}

	public static String obtenerUrl(String nombreArchivo) {
		return URLS.get(nombreArchivo);
	}

	public static List<String> obtenerNombresImagenes() {
		return Collections.unmodifiableList(new ArrayList<>(URLS.keySet()));
	}

}