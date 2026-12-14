package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import domain.ResultadoTragamonedas;
import domain.Usuario;
import db.GestorBaseDatos;
import main.Aplicacion;

public class VentanaTragamonedas extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final String[] SIMBOLOS = { "CEREZA", "LIMÓN", "SANDÍA", "CAMPANA", "ESTRELLA", "7" };

	private final transient Usuario usuario;
	private final Random aleatorio;
	private final JLabel[] rodillos;
	private final JLabel etiquetaResultado;
	private final JLabel etiquetaSaldo;
	private final JButton botonGirar;
	private final JTextField campoImporte;
	private final DefaultTableModel modeloHistorial;

	private int numeroTirada;
	private boolean estaGirando;
	private double importeTiradaActual;

	public VentanaTragamonedas(Usuario usuario) {
		super("Slots - " + usuario.obtenerNombreUsuario());
		this.usuario = usuario;
		aleatorio = new Random();
		numeroTirada = 0;
		estaGirando = false;
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(820, 610);
		setMinimumSize(new java.awt.Dimension(740, 540));
		setLocationRelativeTo(null);

		JLabel titulo = new JLabel("Máquina de slots");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22.0f));
		titulo.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));
		etiquetaSaldo = new JLabel("Saldo: " + formatearDinero(usuario.obtenerSaldo()) + " €");
		JButton botonPerfil = new JButton("Perfil");
		botonPerfil.addActionListener(evento -> {
			new PerfilDialogo(this, usuario).setVisible(true);
			actualizarEtiquetaSaldo();
		});
		JButton botonCerrarSesion = new JButton("Cerrar sesión");
		botonCerrarSesion.addActionListener(evento -> {
			int respuesta = JOptionPane.showConfirmDialog(this, "¿Quieres cerrar la sesión?",
					"Confirmar cierre de sesión", JOptionPane.YES_NO_OPTION);
			if (respuesta == JOptionPane.YES_OPTION) {
				Aplicacion.cerrarSesion();
			}
		});
		//IAG (herramienta: ChatGPT)
		//ADAPTADO: Código adaptado para mejorar la calidad de creación de paneles
		JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		panelAcciones.add(etiquetaSaldo);
		panelAcciones.add(botonPerfil);
		panelAcciones.add(botonCerrarSesion);
		JPanel panelCabecera = new JPanel(new BorderLayout());
		panelCabecera.add(titulo, BorderLayout.WEST);
		panelCabecera.add(panelAcciones, BorderLayout.EAST);
		panelCabecera.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));

		JPanel panelRodillos = new JPanel(new GridLayout(1, 3, 12, 12));
		panelRodillos.setBorder(BorderFactory.createEmptyBorder(15, 80, 15, 80));
		rodillos = new JLabel[3];
		String[] simbolosIniciales = { "CEREZA", "LIMÓN", "CAMPANA" };
		for (int indice = 0; indice < rodillos.length; indice++) {
			rodillos[indice] = new JLabel("", JLabel.CENTER);
			rodillos[indice].setOpaque(true);
			rodillos[indice].setBackground(new Color(245, 245, 245));
			rodillos[indice].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
			rodillos[indice]
					.setIcon(UtilImagenes.cargarIcono(obtenerImagenSimbolo(simbolosIniciales[indice]), 125, 125));
			panelRodillos.add(rodillos[indice]);
		}

		botonGirar = new JButton("Girar");
		botonGirar.addActionListener(evento -> girar());
		campoImporte = new JTextField("1,00", 8);
		etiquetaResultado = new JLabel("Tres símbolos iguales: premio x100. Pulsa Girar para jugar.", JLabel.CENTER);
		etiquetaResultado.setOpaque(true);
		etiquetaResultado.setForeground(new Color(70, 78, 88));
		etiquetaResultado.setBackground(new Color(242, 244, 247));
		etiquetaResultado.setFont(etiquetaResultado.getFont().deriveFont(Font.BOLD, 13.0f));
		etiquetaResultado.setBorder(BorderFactory.createEmptyBorder(9, 8, 9, 8));
		JPanel panelEntrada = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
		panelEntrada.add(new JLabel("Importe por tirada (€):"));
		panelEntrada.add(campoImporte);
		panelEntrada.add(botonGirar);
		JPanel panelControles = new JPanel(new BorderLayout(0, 5));
		panelControles.add(panelEntrada, BorderLayout.NORTH);
		panelControles.add(etiquetaResultado, BorderLayout.SOUTH);

		String[] columnas = { "N.º", "Combinación", "Resultado" };
		modeloHistorial = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		JTable tablaHistorial = new JTable(modeloHistorial);
		tablaHistorial.setRowHeight(24);

		DefaultTableCellRenderer representadorCentrado = new DefaultTableCellRenderer();
		representadorCentrado.setHorizontalAlignment(SwingConstants.CENTER);
		tablaHistorial.setDefaultRenderer(Object.class, representadorCentrado);
		DefaultTableCellRenderer representadorCabecera = new DefaultTableCellRenderer();
		representadorCabecera.setHorizontalAlignment(SwingConstants.CENTER);
		representadorCabecera.setFont(tablaHistorial.getTableHeader().getFont().deriveFont(Font.BOLD));
		tablaHistorial.getTableHeader().setDefaultRenderer(representadorCabecera);
		tablaHistorial.getColumnModel().getColumn(2).setCellRenderer(new RepresentadorResultado());
		tablaHistorial.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent evento) {
				int fila = tablaHistorial.getSelectedRow();
				if (fila >= 0) {
					JOptionPane.showMessageDialog(VentanaTragamonedas.this,
							"Tirada " + modeloHistorial.getValueAt(fila, 0) + ": " + modeloHistorial.getValueAt(fila, 1)
									+ " - " + modeloHistorial.getValueAt(fila, 2),
							"Detalle de la tirada", JOptionPane.INFORMATION_MESSAGE);
				}
			}
		});

		JPanel panelSuperior = new JPanel(new BorderLayout());
		panelSuperior.add(panelCabecera, BorderLayout.NORTH);
		panelSuperior.add(panelRodillos, BorderLayout.CENTER);
		panelSuperior.add(panelControles, BorderLayout.SOUTH);

		JPanel panelInferior = new JPanel(new BorderLayout(8, 8));
		panelInferior.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
		panelInferior.add(new JLabel("Historial de esta sesión:"), BorderLayout.NORTH);
		panelInferior.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);

		add(panelSuperior, BorderLayout.NORTH);
		add(panelInferior, BorderLayout.CENTER);
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para el correcto funcionamiento del giro de las slots
	private void girar() {
		if (estaGirando) {
			return;
		}

		try {
			importeTiradaActual = Double.parseDouble(campoImporte.getText().trim().replace(',', '.'));
			if (!Double.isFinite(importeTiradaActual) || importeTiradaActual <= 0.0) {
				throw new NumberFormatException("El importe debe ser positivo.");
			}
			usuario.actualizarSaldo(GestorBaseDatos.obtenerSaldo(usuario.obtenerId()));
			actualizarEtiquetaSaldo();
			if (importeTiradaActual > usuario.obtenerSaldo()) {
				JOptionPane.showMessageDialog(this, "No tienes saldo suficiente para realizar esta tirada.",
						"Saldo insuficiente", JOptionPane.WARNING_MESSAGE);
				return;
			}
		} catch (NumberFormatException excepcion) {
			JOptionPane.showMessageDialog(this, "Introduce un importe numérico mayor que cero.", "Importe no válido",
					JOptionPane.ERROR_MESSAGE);
			campoImporte.requestFocusInWindow();
			return;
		} catch (SQLException excepcion) {
			JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Error de base de datos",
					JOptionPane.ERROR_MESSAGE);
			return;
		}

		estaGirando = true;
		botonGirar.setEnabled(false);
		mostrarMensajeResultado("Girando...", false);

		Thread hiloGiro = new Thread(() -> {
			try {
				for (int paso = 0; paso < 10; paso++) {
					String[] combinacionProvisional = generarCombinacion();
					SwingUtilities.invokeLater(() -> actualizarRodillos(combinacionProvisional));
					Thread.sleep(100);
				}
				String[] combinacionFinal = generarCombinacion();
				boolean hayPremio = esPremio(combinacionFinal);
				String textoCombinacion = convertirATexto(combinacionFinal);

				SwingUtilities.invokeLater(() -> finalizarTirada(combinacionFinal, textoCombinacion, hayPremio));
			} catch (InterruptedException excepcion) {
				Thread.currentThread().interrupt();
				SwingUtilities.invokeLater(() -> {
					mostrarMensajeResultado("La tirada se ha interrumpido.", false);
					botonGirar.setEnabled(true);
					estaGirando = false;
				});
			}
		}, "hilo-giro-tragamonedas");
		hiloGiro.setDaemon(true);
		hiloGiro.start();
	}

	private void actualizarRodillos(String[] combinacion) {
		for (int indice = 0; indice < rodillos.length; indice++) {
			rodillos[indice].setIcon(UtilImagenes.cargarIcono(obtenerImagenSimbolo(combinacion[indice]), 125, 125));
			rodillos[indice].setText("");
			rodillos[indice].setToolTipText(combinacion[indice]);
		}
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Adaptado para optimizar el código.
	private void finalizarTirada(String[] combinacion, String textoCombinacion, boolean hayPremio) {
		actualizarRodillos(combinacion);
		double retornoPotencial = importeTiradaActual * 100.0;
		double retornoObtenido = hayPremio ? retornoPotencial : 0.0;

		try {
			boolean registrada = GestorBaseDatos.registrarMovimiento(usuario, "Slots", textoCombinacion, 100.0,
					importeTiradaActual, retornoPotencial, retornoObtenido, hayPremio ? "PREMIO" : "Sin premio");
			if (!registrada) {
				usuario.actualizarSaldo(GestorBaseDatos.obtenerSaldo(usuario.obtenerId()));
				actualizarEtiquetaSaldo();
				mostrarMensajeResultado("No hay saldo suficiente para guardar esta tirada.", false);
				return;
			}

			numeroTirada++;
			ResultadoTragamonedas resultado = new ResultadoTragamonedas(numeroTirada, textoCombinacion, hayPremio);
			modeloHistorial.insertRow(0, new Object[] { resultado.obtenerNumero(), resultado.obtenerCombinacion(),
					resultado.haGanado() ? "PREMIO" : "Sin premio" });
			usuario.registrarTiradaSlots();
			actualizarEtiquetaSaldo();
			if (hayPremio) {
				mostrarMensajeResultado("¡PREMIO! Tres símbolos iguales. Retorno bruto x100: "
						+ formatearDinero(retornoObtenido) + " €.", true);
			} else {
				mostrarMensajeResultado("Sin premio. Has perdido " + formatearDinero(importeTiradaActual) + " €.",
						false);
			}
		} catch (SQLException excepcion) {
			mostrarMensajeResultado("No se ha podido guardar la tirada.", false);
			JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Error de base de datos",
					JOptionPane.ERROR_MESSAGE);
		} finally {
			botonGirar.setEnabled(true);
			estaGirando = false;
		}
	}

	private String obtenerImagenSimbolo(String simbolo) {
		switch (simbolo) {
		case "CEREZA":
			return "cerezas.png";
		case "LIMÓN":
			return "limon.png";
		case "SANDÍA":
			return "sandia.png";
		case "CAMPANA":
			return "campana.png";
		case "ESTRELLA":
			return "estrella.png";
		case "7":
			return "siete.png";
		default:
			return "cerezas.png";
		}
	}

	private void actualizarEtiquetaSaldo() {
		etiquetaSaldo.setText("Saldo: " + formatearDinero(usuario.obtenerSaldo()) + " €");
	}

	private String formatearDinero(double importe) {
		return new java.text.DecimalFormat("0.00").format(importe);
	}

	private void mostrarMensajeResultado(String mensaje, boolean hayPremio) {
		etiquetaResultado.setText(mensaje);
		if (hayPremio) {
			etiquetaResultado.setForeground(new Color(20, 115, 60));
			etiquetaResultado.setBackground(new Color(225, 245, 232));
		} else {
			etiquetaResultado.setForeground(new Color(70, 78, 88));
			etiquetaResultado.setBackground(new Color(242, 244, 247));
		}
	}

	private String[] generarCombinacion() {
		return new String[] { simboloAleatorio(), simboloAleatorio(), simboloAleatorio() };
	}

	private String simboloAleatorio() {
		return SIMBOLOS[aleatorio.nextInt(SIMBOLOS.length)];
	}

	private boolean esPremio(String[] combinacion) {
		return combinacion[0].equals(combinacion[1]) && combinacion[1].equals(combinacion[2]);
	}

	private String convertirATexto(String[] combinacion) {
		return combinacion[0] + " - " + combinacion[1] + " - " + combinacion[2];
	}
	

	private static class RepresentadorResultado extends DefaultTableCellRenderer {
		private static final long serialVersionUID = 1L;

		@Override
		public java.awt.Component getTableCellRendererComponent(JTable tabla, Object valor, boolean estaSeleccionado,
				boolean tieneFoco, int fila, int columna) {
			super.getTableCellRendererComponent(tabla, valor, estaSeleccionado, tieneFoco, fila, columna);
			setHorizontalAlignment(JLabel.CENTER);

			if (estaSeleccionado) {
				setForeground(tabla.getSelectionForeground());
				setBackground(tabla.getSelectionBackground());
			} else {
				setForeground("PREMIO".equals(valor) ? new Color(20, 125, 65) : tabla.getForeground());
				setBackground(tabla.getBackground());
			}

			setFont(tabla.getFont());
			if ("PREMIO".equals(valor)) {
				setFont(getFont().deriveFont(Font.BOLD));
			}
			return this;
		}
	}

}
