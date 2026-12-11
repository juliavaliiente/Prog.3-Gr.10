package gui;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;

public final class UtilImagenes {

	private UtilImagenes() {
	}

	public static ImageIcon cargarIcono(String nombre, int ancho, int alto) {
		ImageIcon icono = null;
		File archivo = new File("resources/images", nombre);
		if (archivo.isFile()) {
			icono = new ImageIcon(archivo.getPath());
		} else {
			URL recurso = UtilImagenes.class.getResource("/images/" + nombre);
			if (recurso != null) {
				icono = new ImageIcon(recurso);
			}
		}

		if (icono == null || icono.getIconWidth() <= 0) {
			return new ImageIcon();
		}

		Image imagen = icono.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
		return new ImageIcon(imagen);
	}

	public static void descargarImagenesDeportivasEnSegundoPlano(Runnable alFinalizar) {
		Thread hilo = new Thread(() -> {
			List<String> nombres = FuentesImagenesDeportivas.obtenerNombresImagenes();
			for (String nombre : nombres) {
				File archivo = new File("resources/images", nombre);
				if (!esImagenValida(archivo)) {
					if (archivo.exists()) {
						archivo.delete();
					}
					descargarImagen(nombre, archivo);
				}
			}
			if (alFinalizar != null) {
				SwingUtilities.invokeLater(alFinalizar);
			}
		}, "descarga-imagenes-deportivas");
		hilo.setDaemon(true);
		hilo.start();
	}

	private static boolean esImagenValida(File archivo) {
		if (!archivo.isFile() || archivo.length() == 0) {
			return false;
		}
		try {
			return ImageIO.read(archivo) != null;
		} catch (IOException excepcion) {
			return false;
		}
	}

	private static void descargarImagen(String nombre, File destino) {
		String direccion = FuentesImagenesDeportivas.obtenerUrl(nombre);
		if (direccion == null) {
			return;
		}

		try {
			URLConnection conexion = URI.create(direccion).toURL().openConnection();
			conexion.setConnectTimeout(5000);
			conexion.setReadTimeout(7000);
			conexion.setRequestProperty("User-Agent", "Mozilla/5.0 CasaApuestas/1.0");
			conexion.setRequestProperty("Accept", "image/png,image/*;q=0.9,*/*;q=0.5");

			BufferedImage imagen;
			try (InputStream entrada = conexion.getInputStream()) {
				imagen = ImageIO.read(entrada);
			}

			if (imagen == null) {
				System.err.println("La fuente no devolvió una imagen válida: " + nombre);
				return;
			}

			File carpeta = destino.getParentFile();
			if (carpeta != null && !carpeta.exists() && !carpeta.mkdirs()) {
				System.err.println("No se pudo crear la carpeta de imágenes: " + carpeta.getPath());
				return;
			}

			if (!ImageIO.write(imagen, "png", destino)) {
				System.err.println("No se pudo guardar la imagen PNG: " + nombre);
			}
		} catch (IOException | IllegalArgumentException excepcion) {
			System.err.println("No se pudo descargar " + nombre + ": " + excepcion.getMessage());
		}
	}

}