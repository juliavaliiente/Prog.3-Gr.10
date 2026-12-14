package db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import domain.Movimiento;
import domain.Usuario;

public final class GestorBaseDatos {

	private static final Path RUTA_BASE_DATOS = Paths.get("resources", "db", "casa_apuestas.db");
	private static final double SALDO_INICIAL = 100.0;

	private GestorBaseDatos() {
	}

	public static void inicializarBaseDatos() throws SQLException {
		try {
			Files.createDirectories(RUTA_BASE_DATOS.getParent());
		} catch (IOException excepcion) {
			throw new SQLException("No se ha podido crear la carpeta de la base de datos.", excepcion);
		}

		try (Connection conexion = obtenerConexion(); Statement sentencia = conexion.createStatement()) {
			sentencia.executeUpdate("CREATE TABLE IF NOT EXISTS usuarios (" + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
					+ "nombre_usuario TEXT NOT NULL UNIQUE, " + "saldo REAL NOT NULL DEFAULT 100.0 CHECK (saldo >= 0)"
					+ ")");
			sentencia.executeUpdate("CREATE TABLE IF NOT EXISTS movimientos ("
					+ "id INTEGER PRIMARY KEY AUTOINCREMENT, " + "usuario_id INTEGER NOT NULL, "
					+ "seccion TEXT NOT NULL, " + "actividad TEXT NOT NULL, " + "cuota REAL NOT NULL, "
					+ "importe REAL NOT NULL CHECK (importe > 0), " + "retorno_potencial REAL NOT NULL DEFAULT 0, "
					+ "retorno_obtenido REAL NOT NULL DEFAULT 0, " + "resultado TEXT NOT NULL, "
					+ "fecha TEXT NOT NULL DEFAULT (datetime('now', 'localtime')), "
					+ "FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE" + ")");
		}
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para conectar correctamente el programa con la base de datos
	private static Connection obtenerConexion() throws SQLException {
		try {
			Class.forName("org.sqlite.JDBC");
		} catch (ClassNotFoundException excepcion) {
			throw new SQLException(
					"No se encuentra el controlador SQLite JDBC. Añade sqlite-jdbc a la carpeta lib y al Build Path.",
					excepcion);
		}

		Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + RUTA_BASE_DATOS.toString());
		try (Statement sentencia = conexion.createStatement()) {
			sentencia.execute("PRAGMA foreign_keys = ON");
		}
		return conexion;
	}

	public static Usuario obtenerOCrearUsuario(String nombreUsuario, int longitudContraseña) throws SQLException {
		if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre de usuario no puede estar vacío.");
		}

		try (Connection conexion = obtenerConexion()) {
			String consulta = "SELECT id, saldo FROM usuarios WHERE nombre_usuario = ?";
			try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
				sentencia.setString(1, nombreUsuario.trim());
				try (ResultSet resultado = sentencia.executeQuery()) {
					if (resultado.next()) {
						return new Usuario(resultado.getInt("id"), nombreUsuario, longitudContraseña,
								resultado.getDouble("saldo"));
					}
				}
			}

			String insercion = "INSERT OR IGNORE INTO usuarios (nombre_usuario, saldo) VALUES (?, ?)";
			try (PreparedStatement sentencia = conexion.prepareStatement(insercion)) {
				sentencia.setString(1, nombreUsuario.trim());
				sentencia.setDouble(2, SALDO_INICIAL);
				sentencia.executeUpdate();
			}

			try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
				sentencia.setString(1, nombreUsuario.trim());
				try (ResultSet resultado = sentencia.executeQuery()) {
					if (resultado.next()) {
						return new Usuario(resultado.getInt("id"), nombreUsuario, longitudContraseña,
								resultado.getDouble("saldo"));
					}
				}
			}
		}
		throw new SQLException("No se ha podido crear o recuperar el usuario.");
	}

	public static boolean anadirSaldo(Usuario usuario, double importe) throws SQLException {
		if (usuario == null || !Double.isFinite(importe) || importe <= 0.0) {
			throw new IllegalArgumentException("El importe que se desea añadir no es válido.");
		}

		try (Connection conexion = obtenerConexion();
				PreparedStatement sentencia = conexion
						.prepareStatement("UPDATE usuarios SET saldo = saldo + ? WHERE id = ?")) {
			sentencia.setDouble(1, importe);
			sentencia.setInt(2, usuario.obtenerId());
			if (sentencia.executeUpdate() != 1) {
				return false;
			}
		}
		usuario.actualizarSaldo(obtenerSaldo(usuario.obtenerId()));
		return true;
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para comprobar los datos, quitar el dinero de la cuenta y guardar la apuesta.
	public static boolean registrarMovimiento(Usuario usuario, String seccion, String actividad, double cuota,
			double importe, double retornoPotencial, double retornoObtenido, String resultado) throws SQLException {
		if (usuario == null || seccion == null || seccion.trim().isEmpty() || actividad == null
				|| actividad.trim().isEmpty() || resultado == null || resultado.trim().isEmpty()
				|| !Double.isFinite(cuota) || cuota < 0.0 || !Double.isFinite(importe) || importe <= 0.0
				|| !Double.isFinite(retornoPotencial) || retornoPotencial < 0.0 || !Double.isFinite(retornoObtenido)
				|| retornoObtenido < 0.0) {
			throw new IllegalArgumentException("Los datos del movimiento no son válidos.");
		}

		try (Connection conexion = obtenerConexion()) {
			conexion.setAutoCommit(false);
			try {
				String actualizarSaldo = "UPDATE usuarios SET saldo = saldo - ? + ? " + "WHERE id = ? AND saldo >= ?";
				try (PreparedStatement sentencia = conexion.prepareStatement(actualizarSaldo)) {
					sentencia.setDouble(1, importe);
					sentencia.setDouble(2, retornoObtenido);
					sentencia.setInt(3, usuario.obtenerId());
					sentencia.setDouble(4, importe);
					if (sentencia.executeUpdate() != 1) {
						conexion.rollback();
						return false;
					}
				}

				String insercion = "INSERT INTO movimientos (usuario_id, seccion, actividad, cuota, "
						+ "importe, retorno_potencial, retorno_obtenido, resultado) "
						+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
				try (PreparedStatement sentencia = conexion.prepareStatement(insercion)) {
					sentencia.setInt(1, usuario.obtenerId());
					sentencia.setString(2, seccion);
					sentencia.setString(3, actividad);
					sentencia.setDouble(4, cuota);
					sentencia.setDouble(5, importe);
					sentencia.setDouble(6, retornoPotencial);
					sentencia.setDouble(7, retornoObtenido);
					sentencia.setString(8, resultado);
					sentencia.executeUpdate();
				}

				double saldoActual = consultarSaldo(conexion, usuario.obtenerId());
				conexion.commit();
				usuario.actualizarSaldo(saldoActual);
				return true;
			} catch (SQLException excepcion) {
				conexion.rollback();
				throw excepcion;
			}
		}
	}

	public static List<Movimiento> obtenerMovimientos(int idUsuario) throws SQLException {
		List<Movimiento> movimientos = new ArrayList<>();
		String consulta = "SELECT id, seccion, actividad, cuota, importe, retorno_potencial, "
				+ "retorno_obtenido, resultado, fecha FROM movimientos " + "WHERE usuario_id = ? ORDER BY id DESC";

		try (Connection conexion = obtenerConexion();
				PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
			sentencia.setInt(1, idUsuario);
			try (ResultSet resultado = sentencia.executeQuery()) {
				while (resultado.next()) {
					movimientos.add(new Movimiento(resultado.getInt("id"), resultado.getString("seccion"),
							resultado.getString("actividad"), resultado.getDouble("cuota"),
							resultado.getDouble("importe"), resultado.getDouble("retorno_potencial"),
							resultado.getDouble("retorno_obtenido"), resultado.getString("resultado"),
							resultado.getString("fecha")));
				}
			}
		}
		return movimientos;
	}

	public static boolean eliminarMovimiento(Usuario usuario, int idMovimiento) throws SQLException {
		if (usuario == null || idMovimiento <= 0) {
			return false;
		}

		try (Connection conexion = obtenerConexion()) {
			conexion.setAutoCommit(false);
			try {
				double importe;
				double retornoObtenido;
				String consulta = "SELECT importe, retorno_obtenido FROM movimientos "
						+ "WHERE id = ? AND usuario_id = ?";
				try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
					sentencia.setInt(1, idMovimiento);
					sentencia.setInt(2, usuario.obtenerId());
					try (ResultSet resultado = sentencia.executeQuery()) {
						if (!resultado.next()) {
							conexion.rollback();
							return false;
						}
						importe = resultado.getDouble("importe");
						retornoObtenido = resultado.getDouble("retorno_obtenido");
					}
				}

				String devolverSaldo = "UPDATE usuarios SET saldo = saldo + ? - ? "
						+ "WHERE id = ? AND saldo + ? - ? >= 0";
				try (PreparedStatement sentencia = conexion.prepareStatement(devolverSaldo)) {
					sentencia.setDouble(1, importe);
					sentencia.setDouble(2, retornoObtenido);
					sentencia.setInt(3, usuario.obtenerId());
					sentencia.setDouble(4, importe);
					sentencia.setDouble(5, retornoObtenido);
					if (sentencia.executeUpdate() != 1) {
						conexion.rollback();
						return false;
					}
				}

				try (PreparedStatement sentencia = conexion
						.prepareStatement("DELETE FROM movimientos WHERE id = ? AND usuario_id = ?")) {
					sentencia.setInt(1, idMovimiento);
					sentencia.setInt(2, usuario.obtenerId());
					if (sentencia.executeUpdate() != 1) {
						conexion.rollback();
						return false;
					}
				}

				double saldoActual = consultarSaldo(conexion, usuario.obtenerId());
				conexion.commit();
				usuario.actualizarSaldo(saldoActual);
				return true;
			} catch (SQLException excepcion) {
				conexion.rollback();
				throw excepcion;
			}
		}
	}

	public static double obtenerSaldo(int idUsuario) throws SQLException {
		try (Connection conexion = obtenerConexion()) {
			return consultarSaldo(conexion, idUsuario);
		}
	}

	private static double consultarSaldo(Connection conexion, int idUsuario) throws SQLException {
		try (PreparedStatement sentencia = conexion.prepareStatement("SELECT saldo FROM usuarios WHERE id = ?")) {
			sentencia.setInt(1, idUsuario);
			try (ResultSet resultado = sentencia.executeQuery()) {
				if (resultado.next()) {
					return resultado.getDouble("saldo");
				}
			}
		}
		throw new SQLException("No se ha encontrado el saldo del usuario.");
	}

}
