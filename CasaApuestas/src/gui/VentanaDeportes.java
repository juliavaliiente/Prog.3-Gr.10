package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import domain.OpcionApuesta;
import domain.MercadoPartidos;
import domain.RepertorioDeportivo;
import domain.Usuario;
import db.GestorBaseDatos;
import main.Aplicacion;

public class VentanaDeportes extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final Random ALEATORIO = new Random();
	private static final String MENSAJE_CUPON_VACIO = "Todavía no has seleccionado ninguna apuesta.";

	private final transient Usuario usuario;

	private final transient List<MercadoPartidos> mercados;
	private final transient Map<String, OpcionApuesta> apuestasSeleccionadas;
	private final JTable tablaMercados;
	private final DefaultListModel<String> modeloCuponApuestas;
	private final JLabel etiquetaSeleccion;
	private final JLabel etiquetaCuotaCombinada;
	private final JTextField campoImporte;
	private JLabel etiquetaSaldo;

	public VentanaDeportes(Usuario usuario) {
		super("Apuestas deportivas - " + usuario.obtenerNombreUsuario());
		this.usuario = usuario;
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(1080, 610);
		setMinimumSize(new Dimension(900, 520));
		setLocationRelativeTo(null);

		mercados = RepertorioDeportivo.crearMercadosAleatorios();
		apuestasSeleccionadas = new LinkedHashMap<>();
		modeloCuponApuestas = new DefaultListModel<>();

		String[] columnas = { "PARTIDO", "1", "X", "2" };
		DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		for (MercadoPartidos mercado : mercados) {
			Object[] fila = new Object[4];
			fila[0] = mercado;

			if (mercado.obtenerNumeroSelecciones() == 2) {
				fila[1] = Double.valueOf(mercado.obtenerCuota(0));
				fila[2] = null;
				fila[3] = Double.valueOf(mercado.obtenerCuota(1));
			} else {
				for (int indice = 0; indice < 3; indice++) {
					fila[indice + 1] = Double.valueOf(mercado.obtenerCuota(indice));
				}
			}
			modelo.addRow(fila);
		}

		tablaMercados = new JTable(modelo);
		tablaMercados.setRowHeight(58);
		tablaMercados.setIntercellSpacing(new Dimension(8, 8));
		tablaMercados.setShowGrid(false);
		tablaMercados.setFillsViewportHeight(true);
		tablaMercados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tablaMercados.setCellSelectionEnabled(false);
		tablaMercados.setRowSelectionAllowed(false);
		tablaMercados.setColumnSelectionAllowed(false);
		tablaMercados.setAutoCreateRowSorter(false);
		tablaMercados.setBackground(new Color(245, 247, 250));
		tablaMercados.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		tablaMercados.getTableHeader().setReorderingAllowed(false);
		tablaMercados.getTableHeader().setFont(tablaMercados.getTableHeader().getFont().deriveFont(Font.BOLD, 12.0f));
		tablaMercados.getTableHeader().setPreferredSize(new Dimension(0, 34));
		tablaMercados.getColumnModel().getColumn(0).setPreferredWidth(430);
		tablaMercados.getColumnModel().getColumn(0).setMinWidth(330);
		tablaMercados.getColumnModel().getColumn(0).setCellRenderer(new RepresentadorPartido());
		for (int columna = 1; columna <= 3; columna++) {
			tablaMercados.getColumnModel().getColumn(columna).setPreferredWidth(105);
			tablaMercados.getColumnModel().getColumn(columna)
					.setCellRenderer(new RepresentadorCuotas(mercados, apuestasSeleccionadas));
		}

		tablaMercados.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent evento) {
				int filaVista = tablaMercados.rowAtPoint(evento.getPoint());
				int columnaVista = tablaMercados.columnAtPoint(evento.getPoint());
				if (filaVista < 0 || columnaVista < 1 || columnaVista > 3) {
					return;
				}

				int filaModelo = tablaMercados.convertRowIndexToModel(filaVista);
				Object valor = tablaMercados.getModel().getValueAt(filaModelo, columnaVista);
				if (valor instanceof Number) {
					MercadoPartidos mercado = mercados.get(filaModelo);
					int indiceSeleccion = mercado.obtenerNumeroSelecciones() == 2 && columnaVista == 3 ? 1
							: columnaVista - 1;
					alternarSeleccionApuesta(filaModelo, indiceSeleccion);
				}
			}
		});

		etiquetaSeleccion = new JLabel("Pulsa una cuota para añadir esa selección a tu apuesta.");
		etiquetaSeleccion.setBorder(BorderFactory.createEmptyBorder(8, 2, 4, 2));

		etiquetaCuotaCombinada = new JLabel("Cuota combinada: —");
		etiquetaCuotaCombinada.setFont(etiquetaCuotaCombinada.getFont().deriveFont(Font.BOLD, 14.0f));
		campoImporte = new JTextField("10,00", 10);

		JPanel cabecera = crearCabecera();
		JPanel panelTabla = new JPanel(new BorderLayout(0, 7));
		panelTabla.add(etiquetaSeleccion, BorderLayout.NORTH);
		panelTabla.add(new JScrollPane(tablaMercados), BorderLayout.CENTER);

		JPanel contenido = new JPanel(new BorderLayout(14, 0));
		contenido.add(panelTabla, BorderLayout.CENTER);
		contenido.add(crearPanelCupon(), BorderLayout.EAST);
		contenido.setBorder(BorderFactory.createEmptyBorder(0, 14, 14, 14));

		add(cabecera, BorderLayout.NORTH);
		add(contenido, BorderLayout.CENTER);
		actualizarCupon(null);
		UtilImagenes.descargarImagenesDeportivasEnSegundoPlano(tablaMercados::repaint);
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para mejorar la creación de la cabecera.
	private JPanel crearCabecera() {
		JPanel panel = new JPanel(new BorderLayout(12, 5));
		panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));

		JLabel titulo = new JLabel("Apuestas deportivas");
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 21.0f));
		etiquetaSaldo = new JLabel("Saldo: " + formatearDinero(usuario.obtenerSaldo()) + " €");

		JPanel panelTexto = new JPanel(new BorderLayout(0, 4));
		panelTexto.add(titulo, BorderLayout.NORTH);
		panel.add(panelTexto, BorderLayout.CENTER);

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
		JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		panelAcciones.add(etiquetaSaldo);
		panelAcciones.add(botonPerfil);
		panelAcciones.add(botonCerrarSesion);
		panel.add(panelAcciones, BorderLayout.EAST);
		return panel;
	}

	private void actualizarEtiquetaSaldo() {
		etiquetaSaldo.setText("Saldo: " + formatearDinero(usuario.obtenerSaldo()) + " €");
	}

	private JPanel crearPanelCupon() {
		JPanel panel = new JPanel(new BorderLayout(8, 8));
		panel.setPreferredSize(new Dimension(315, 0));
		panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder("Tu apuesta"),
				BorderFactory.createEmptyBorder(7, 8, 8, 8)));

		JLabel instrucciones = new JLabel("Selecciones añadidas");
		instrucciones.setFont(instrucciones.getFont().deriveFont(Font.BOLD));
		JList<String> listaApuestas = new JList<>(modeloCuponApuestas);
		listaApuestas.setVisibleRowCount(8);
		listaApuestas.setFixedCellHeight(42);

		listaApuestas.setCellRenderer(new DefaultListCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getListCellRendererComponent(javax.swing.JList<?> lista, Object valor, int indice,
					boolean estaSeleccionado, boolean celdaTieneFoco) {
				JLabel etiqueta = (JLabel) super.getListCellRendererComponent(lista, valor, indice, estaSeleccionado,
						celdaTieneFoco);
				etiqueta.setBorder(BorderFactory.createEmptyBorder(5, 7, 5, 7));
				if (MENSAJE_CUPON_VACIO.equals(valor)) {
					etiqueta.setText("<html>" + MENSAJE_CUPON_VACIO + "</html>");
					etiqueta.setForeground(new Color(115, 122, 132));
					etiqueta.setBackground(lista.getBackground());
					etiqueta.setFont(etiqueta.getFont().deriveFont(Font.ITALIC));
					etiqueta.setEnabled(true);
				} else {
					etiqueta.setText("<html>" + valor.toString().replace(" | ", "<br>") + "</html>");
					etiqueta.setForeground(estaSeleccionado ? lista.getSelectionForeground() : lista.getForeground());
					etiqueta.setBackground(estaSeleccionado ? lista.getSelectionBackground() : lista.getBackground());
					etiqueta.setFont(lista.getFont());
				}
				return etiqueta;
			}
		});

		JButton botonLimpiar = new JButton("Vaciar selección");
		botonLimpiar.addActionListener(evento -> {
			apuestasSeleccionadas.clear();
			actualizarCupon(null);
			tablaMercados.clearSelection();
			tablaMercados.repaint();
		});

		JPanel panelLista = new JPanel(new BorderLayout(0, 6));
		panelLista.add(instrucciones, BorderLayout.NORTH);
		panelLista.add(new JScrollPane(listaApuestas), BorderLayout.CENTER);
		panelLista.add(botonLimpiar, BorderLayout.SOUTH);

		JLabel etiquetaImporte = new JLabel("Importe (€):");
		JButton botonCalcular = new JButton("Confirmar apuesta");
		botonCalcular.addActionListener(evento -> calcularRetornoPotencial());

		JPanel panelCalculo = new JPanel(new java.awt.GridLayout(0, 1, 5, 5));
		panelCalculo.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
		panelCalculo.add(etiquetaCuotaCombinada);
		panelCalculo.add(etiquetaImporte);
		panelCalculo.add(campoImporte);
		panelCalculo.add(botonCalcular);

		panel.add(panelLista, BorderLayout.CENTER);
		panel.add(panelCalculo, BorderLayout.SOUTH);
		return panel;
	}

	private void alternarSeleccionApuesta(int indiceMercado, int indiceSeleccion) {
		MercadoPartidos mercado = mercados.get(indiceMercado);
		String seleccion = mercado.obtenerSeleccion(indiceSeleccion);
		OpcionApuesta actual = apuestasSeleccionadas.get(mercado.obtenerEvento());

		if (actual != null && actual.obtenerSeleccion().equals(seleccion)) {
			apuestasSeleccionadas.remove(mercado.obtenerEvento());
			actualizarCupon("Selección eliminada: " + mercado.obtenerEvento() + " · " + seleccion);
		} else {
			OpcionApuesta nuevaOpcion = new OpcionApuesta(mercado.obtenerDeporte(), mercado.obtenerEvento(), seleccion,
					mercado.obtenerCuota(indiceSeleccion));
			apuestasSeleccionadas.put(mercado.obtenerEvento(), nuevaOpcion);
			usuario.registrarSeleccionDeportiva();
			actualizarCupon("Selección añadida: " + mercado.obtenerEvento() + " · " + seleccion);
		}
		tablaMercados.repaint();
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para actualizar correctamente el cupón
	private void actualizarCupon(String mensaje) {
		modeloCuponApuestas.clear();
		double cuotaCombinada = 1.0;
		if (apuestasSeleccionadas.isEmpty()) {
			modeloCuponApuestas.addElement(MENSAJE_CUPON_VACIO);
		}
		for (OpcionApuesta opcion : apuestasSeleccionadas.values()) {
			modeloCuponApuestas.addElement(opcion.obtenerEvento() + " | " + opcion.obtenerDeporte() + " · "
					+ opcion.obtenerSeleccion() + " @ " + formatearCuota(opcion.obtenerCuota()));
			cuotaCombinada *= opcion.obtenerCuota();
		}

		if (apuestasSeleccionadas.isEmpty()) {
			etiquetaCuotaCombinada.setText("Cuota combinada: —");
			etiquetaSeleccion
					.setText(mensaje == null ? "Pulsa una cuota para añadir esa selección a tu apuesta." : mensaje);
		} else {
			etiquetaCuotaCombinada.setText("Cuota combinada: " + formatearCuota(cuotaCombinada));
			etiquetaSeleccion
					.setText(mensaje == null ? "Selecciones en tu apuesta: " + apuestasSeleccionadas.size() : mensaje);
		}
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para calcular eficazmente el retorno de las apuestas
	private void calcularRetornoPotencial() {
		if (apuestasSeleccionadas.isEmpty()) {
			JOptionPane.showMessageDialog(this,
					"Pulsa primero una o varias cuotas para añadir selecciones a tu apuesta.", "No hay selecciones",
					JOptionPane.WARNING_MESSAGE);
			return;
		}

		try {
			double importe = Double.parseDouble(campoImporte.getText().trim().replace(',', '.'));
			if (!Double.isFinite(importe) || importe <= 0.0) {
				throw new NumberFormatException("El importe debe ser positivo.");
			}
			if (importe > usuario.obtenerSaldo()) {
				JOptionPane.showMessageDialog(
						this, "No tienes saldo suficiente. Tu saldo actual es "
								+ formatearDinero(usuario.obtenerSaldo()) + " €.",
						"Saldo insuficiente", JOptionPane.WARNING_MESSAGE);
				return;
			}

			double cuotaCombinada = 1.0;
			StringBuilder descripcion = new StringBuilder();
			for (OpcionApuesta opcion : apuestasSeleccionadas.values()) {
				cuotaCombinada *= opcion.obtenerCuota();
				if (descripcion.length() > 0) {
					descripcion.append("; ");
				}
				descripcion.append(opcion.obtenerEvento()).append(" (").append(opcion.obtenerSeleccion()).append(") @ ")
						.append(formatearCuota(opcion.obtenerCuota()));
			}
			double probabilidadAcierto = calcularProbabilidadAciertoCombinada();
			double retornoPotencial = importe * cuotaCombinada;
			double beneficioPotencial = retornoPotencial - importe;
			String resumen = "Número de selecciones: " + apuestasSeleccionadas.size() + "\n" + "Importe: "
					+ formatearDinero(importe) + " €\n" + "Cuota combinada: " + formatearCuota(cuotaCombinada) + "\n"
					+ "Probabilidad estimada de acertar: " + formatearPorcentaje(probabilidadAcierto) + "\n"
					+ "Retorno bruto potencial: " + formatearDinero(retornoPotencial) + " €\n" + "Beneficio potencial: "
					+ formatearDinero(beneficioPotencial) + " €\n" + "Saldo después de registrar: "
					+ formatearDinero(usuario.obtenerSaldo() - importe) + " €\n\n"
					+ "El resultado se simulará aleatoriamente al confirmar.\n" + "¿Quieres confirmar la apuesta?";
			int respuesta = JOptionPane.showConfirmDialog(this, resumen, "Confirmar apuesta",
					JOptionPane.YES_NO_OPTION);
			if (respuesta != JOptionPane.YES_OPTION) {
				return;
			}

			boolean haGanado = ALEATORIO.nextDouble() < probabilidadAcierto;
			double retornoObtenido = haGanado ? retornoPotencial : 0.0;
			String resultado = haGanado ? "Ganada" : "Perdida";
			boolean registrada = GestorBaseDatos.registrarMovimiento(usuario, "Deportes", descripcion.toString(),
					cuotaCombinada, importe, retornoPotencial, retornoObtenido, resultado);
			if (!registrada) {
				usuario.actualizarSaldo(GestorBaseDatos.obtenerSaldo(usuario.obtenerId()));
				actualizarEtiquetaSaldo();
				JOptionPane.showMessageDialog(this, "No hay saldo suficiente para registrar esta apuesta.",
						"Saldo insuficiente", JOptionPane.WARNING_MESSAGE);
				return;
			}

			actualizarEtiquetaSaldo();
			apuestasSeleccionadas.clear();
			actualizarCupon("Apuesta registrada correctamente.");
			tablaMercados.repaint();

			String mensajeResultado;
			if (haGanado) {
				mensajeResultado = "¡Has ganado!\nRetorno bruto: " + formatearDinero(retornoObtenido)
						+ " €\nBeneficio: " + formatearDinero(retornoObtenido - importe) + " €";
			} else {
				mensajeResultado = "No has acertado esta apuesta.\nHas perdido " + formatearDinero(importe) + " €.";
			}
			JOptionPane.showMessageDialog(this, mensajeResultado, haGanado ? "Apuesta ganada" : "Apuesta perdida",
					haGanado ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
		} catch (NumberFormatException excepcion) {
			JOptionPane.showMessageDialog(this, "Introduce un importe numérico mayor que cero.", "Importe no válido",
					JOptionPane.ERROR_MESSAGE);
			campoImporte.requestFocusInWindow();
		} catch (SQLException excepcion) {
			JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Error de base de datos",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private double calcularProbabilidadAciertoCombinada() {
		double probabilidadCombinada = 1.0;
		for (OpcionApuesta opcion : apuestasSeleccionadas.values()) {
			boolean encontrada = false;
			for (MercadoPartidos mercado : mercados) {
				if (!mercado.obtenerEvento().equals(opcion.obtenerEvento())) {
					continue;
				}
				for (int indice = 0; indice < mercado.obtenerNumeroSelecciones(); indice++) {
					if (mercado.obtenerSeleccion(indice).equals(opcion.obtenerSeleccion())) {
						probabilidadCombinada *= mercado.obtenerProbabilidadEstimada(indice);
						encontrada = true;
						break;
					}
				}
				if (encontrada) {
					break;
				}
			}
			if (!encontrada) {
				throw new IllegalStateException("No se ha encontrado una selección de la apuesta.");
			}
		}
		return probabilidadCombinada;
	}

	private static String formatearCuota(double cuota) {
		return new DecimalFormat("0.00").format(cuota);
	}

	private static String formatearDinero(double valor) {
		return new DecimalFormat("0.00").format(valor);
	}

	private static String formatearPorcentaje(double valor) {
		return new DecimalFormat("0.00%").format(valor);
	}

	private class RepresentadorPartido extends JPanel implements TableCellRenderer {
		private static final long serialVersionUID = 1L;
		private final JLabel etiquetaLocal = new JLabel();
		private final JLabel etiquetaSeparador = new JLabel("vs");
		private final JLabel etiquetaVisitante = new JLabel();
		private final transient Map<String, Icon> cacheImagenes = new LinkedHashMap<>();

		RepresentadorPartido() {
			setLayout(new FlowLayout(FlowLayout.LEFT, 9, 3));
			setOpaque(true);
			setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 4));
			add(etiquetaLocal);
			add(etiquetaSeparador);
			add(etiquetaVisitante);
			etiquetaSeparador.setFont(etiquetaSeparador.getFont().deriveFont(Font.PLAIN, 11.0f));
			etiquetaSeparador.setForeground(new Color(105, 116, 130));
		}

		@Override
		public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean estaSeleccionado,
				boolean tieneFoco, int fila, int columna) {
			MercadoPartidos mercado = (MercadoPartidos) valor;
			String[] participantes = mercado.obtenerEvento().split(" - ", 2);
			String nombreLocal = participantes.length > 0 ? participantes[0] : mercado.obtenerEvento();
			String nombreVisitante = participantes.length > 1 ? participantes[1] : "";

			configurarParticipante(etiquetaLocal, mercado.obtenerDeporte(), nombreLocal);
			configurarParticipante(etiquetaVisitante, mercado.obtenerDeporte(), nombreVisitante);
			etiquetaSeparador.setVisible(!nombreVisitante.isEmpty());
			etiquetaVisitante.setVisible(!nombreVisitante.isEmpty());

			Color fondo = estaSeleccionado ? tabla.getSelectionBackground() : tabla.getBackground();
			setBackground(fondo);
			setToolTipText(null);
			return this;
		}

		private void configurarParticipante(JLabel etiqueta, String deporte, String participante) {
			etiqueta.setText(participante);
			etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, 12.0f));
			etiqueta.setForeground(new Color(38, 48, 61));
			etiqueta.setHorizontalTextPosition(SwingConstants.RIGHT);
			etiqueta.setHorizontalAlignment(SwingConstants.LEFT);
			etiqueta.setIconTextGap(5);

			if (participante.isEmpty()) {
				etiqueta.setIcon(null);
				etiqueta.setToolTipText(null);
				return;
			}

			String nombreArchivo = RepertorioDeportivo.obtenerNombreImagenParticipante(deporte, participante);
			Icon icono = cacheImagenes.get(nombreArchivo);
			if (icono == null || icono.getIconWidth() <= 0) {
				icono = UtilImagenes.cargarIcono(nombreArchivo, 32, 38);
				if (icono.getIconWidth() > 0) {
					cacheImagenes.put(nombreArchivo, icono);
				}
			}
			etiqueta.setIcon(icono);
			etiqueta.setToolTipText(null);
		}
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para mostrar las cuotas como botones y destacar las selecciones elegidas en la tabla.
	private static class RepresentadorCuotas extends JButton implements TableCellRenderer {
		private static final long serialVersionUID = 1L;
		private final transient List<MercadoPartidos> mercados;
		private final transient Map<String, OpcionApuesta> apuestasSeleccionadas;

		RepresentadorCuotas(List<MercadoPartidos> mercados, Map<String, OpcionApuesta> apuestasSeleccionadas) {
			this.mercados = mercados;
			this.apuestasSeleccionadas = apuestasSeleccionadas;
			setHorizontalAlignment(SwingConstants.CENTER);
			setFont(getFont().deriveFont(Font.BOLD, 14.0f));
			setFocusPainted(false);
			setMargin(new Insets(5, 5, 5, 5));
			setOpaque(true);
		}

		@Override
		public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean estaSeleccionado,
				boolean tieneFoco, int fila, int columna) {
			int filaModelo = tabla.convertRowIndexToModel(fila);
			MercadoPartidos mercado = mercados.get(filaModelo);
			if (!(valor instanceof Number)) {
				setText("");
				setEnabled(false);
				setBackground(tabla.getBackground());
				setForeground(tabla.getForeground());
				setBorder(BorderFactory.createEmptyBorder());
				setToolTipText(null);
				return this;
			}

			int indiceSeleccion = mercado.obtenerNumeroSelecciones() == 2 && columna == 3 ? 1 : columna - 1;
			String seleccion = mercado.obtenerSeleccion(indiceSeleccion);
			OpcionApuesta seleccionActual = apuestasSeleccionadas.get(mercado.obtenerEvento());
			boolean estaElegida = seleccionActual != null && seleccionActual.obtenerSeleccion().equals(seleccion);

			setText(formatearCuota(((Number) valor).doubleValue()));
			setEnabled(true);
			if (estaElegida) {
				setBackground(new Color(25, 135, 85));
				setForeground(Color.WHITE);
				setBorder(BorderFactory.createLineBorder(new Color(15, 105, 65), 2));
				setToolTipText("Seleccionada: " + seleccion + " · pulsa otra vez para quitarla.");
			} else {
				setBackground(new Color(229, 239, 250));
				setForeground(new Color(30, 78, 125));
				setBorder(BorderFactory.createLineBorder(new Color(190, 211, 232), 1));
				setToolTipText("Añadir selección " + seleccion + " a tu apuesta.");
			}
			return this;
		}
	}

}
