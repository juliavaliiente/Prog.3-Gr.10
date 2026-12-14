package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import db.GestorBaseDatos;
import domain.Movimiento;
import domain.Usuario;

public class PerfilDialogo extends JDialog {

	private static final long serialVersionUID = 1L;

	private final transient Usuario usuario;
	private final JLabel etiquetaSaldo;
	private final JTextField campoImporte;
	private final DefaultTableModel modelo;
	private final JTable tablaHistoria;

	public PerfilDialogo(java.awt.Frame ventanaPropietaria, Usuario usuario) {
		super(ventanaPropietaria, "Perfil e historial", true);
		this.usuario = usuario;
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(980, 530);
		setMinimumSize(new java.awt.Dimension(800, 450));
		setLocationRelativeTo(ventanaPropietaria);

		JLabel etiquetaUsuario = new JLabel("Usuario: " + usuario.obtenerNombreUsuario());
		etiquetaUsuario.setBorder(BorderFactory.createEmptyBorder(12, 12, 5, 12));

		JLabel etiquetaContraseña = new JLabel(
				"Contraseña: " + crearMascaraContraseña(usuario.obtenerLongitudContraseña()));
		etiquetaContraseña.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));

		JPanel panelActividad = new JPanel(new GridLayout(2, 1, 4, 4));
		panelActividad.setBorder(BorderFactory.createTitledBorder("Actividad de esta sesión"));
		panelActividad
				.add(new JLabel("Selecciones deportivas añadidas: " + usuario.obtenerSeleccionesDeportivasAñadidas()));
		panelActividad.add(new JLabel("Tiradas de slots: " + usuario.obtenerTiradasDeSlots()));

		etiquetaSaldo = new JLabel();
		actualizarEtiquetaSaldo();
		campoImporte = new JTextField("20,00", 9);
		JButton botonAnadirSaldo = new JButton("Añadir saldo");
		botonAnadirSaldo.addActionListener(evento -> anadirSaldo());

		JPanel panelSaldo = new JPanel();
		panelSaldo.setBorder(BorderFactory.createTitledBorder("Importe disponible para jugar"));
		panelSaldo.add(etiquetaSaldo);
		panelSaldo.add(new JLabel("Importe a añadir (€):"));
		panelSaldo.add(campoImporte);
		panelSaldo.add(botonAnadirSaldo);

		JLabel tituloHistorial = new JLabel("Historial de apuestas y slots");
		tituloHistorial.setFont(tituloHistorial.getFont().deriveFont(Font.BOLD, 15.0f));
		tituloHistorial.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

		JPanel panelCabecera = new JPanel();
		panelCabecera.setLayout(new javax.swing.BoxLayout(panelCabecera, javax.swing.BoxLayout.Y_AXIS));
		panelCabecera.add(etiquetaUsuario);
		panelCabecera.add(etiquetaContraseña);
		panelCabecera.add(panelActividad);
		panelCabecera.add(panelSaldo);
		panelCabecera.add(tituloHistorial);

		String[] columnas = { "ID", "Sección", "Actividad", "Cuota", "Importe (€)", "Retorno potencial (€)",
				"Retorno obtenido (€)", "Estado", "Fecha" };
		modelo = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tablaHistoria = new JTable(modelo);
		tablaHistoria.setRowHeight(25);
		tablaHistoria.setAutoCreateRowSorter(true);
		DefaultTableCellRenderer representadorCentrado = new DefaultTableCellRenderer();
		representadorCentrado.setHorizontalAlignment(JLabel.CENTER);
		tablaHistoria.setDefaultRenderer(Object.class, representadorCentrado);
		tablaHistoria.getColumnModel().getColumn(0).setMinWidth(0);
		tablaHistoria.getColumnModel().getColumn(0).setMaxWidth(0);
		tablaHistoria.getColumnModel().getColumn(0).setPreferredWidth(0);
		tablaHistoria.getColumnModel().getColumn(2).setPreferredWidth(250);
		tablaHistoria.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent evento) {
				if (evento.getClickCount() == 2 && tablaHistoria.getSelectedRow() >= 0) {
					mostrarDetalleSeleccionado();
				}
			}
		});

		JButton botonEliminar = new JButton("Eliminar registro seleccionado");
		botonEliminar.addActionListener(evento -> eliminarRegistroSeleccionado());
		JPanel panelBotones = new JPanel();
		panelBotones.add(botonEliminar);

		add(panelCabecera, BorderLayout.NORTH);
		add(new JScrollPane(tablaHistoria), BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);
		cargarHistorial();
	}

	private void anadirSaldo() {
		try {
			double importe = Double.parseDouble(campoImporte.getText().trim().replace(',', '.'));
			if (!Double.isFinite(importe) || importe <= 0.0) {
				throw new NumberFormatException("El importe debe ser positivo.");
			}
			if (GestorBaseDatos.anadirSaldo(usuario, importe)) {
				actualizarEtiquetaSaldo();
				campoImporte.setText("20,00");
				JOptionPane.showMessageDialog(this, "Se han añadido " + formatearDinero(importe) + " € a tu saldo.",
						"Saldo actualizado", JOptionPane.INFORMATION_MESSAGE);
			} else {
				JOptionPane.showMessageDialog(this, "No se ha podido actualizar el saldo.", "Error",
						JOptionPane.ERROR_MESSAGE);
			}
		} catch (NumberFormatException excepcion) {
			JOptionPane.showMessageDialog(this, "Introduce un importe numérico mayor que cero.", "Importe no válido",
					JOptionPane.ERROR_MESSAGE);
			campoImporte.requestFocusInWindow();
		} catch (SQLException excepcion) {
			mostrarErrorBaseDatos(excepcion);
		}
	}

	private void cargarHistorial() {
		modelo.setRowCount(0);
		try {
			List<Movimiento> movimientos = GestorBaseDatos.obtenerMovimientos(usuario.obtenerId());
			for (Movimiento movimiento : movimientos) {
				modelo.addRow(new Object[] { movimiento.obtenerId(), movimiento.obtenerSeccion(),
						movimiento.obtenerActividad(), formatearDinero(movimiento.obtenerCuota()),
						formatearDinero(movimiento.obtenerImporte()),
						formatearDinero(movimiento.obtenerRetornoPotencial()),
						formatearDinero(movimiento.obtenerRetornoObtenido()), movimiento.obtenerResultado(),
						movimiento.obtenerFecha() });
			}
		} catch (SQLException excepcion) {
			mostrarErrorBaseDatos(excepcion);
		}
	}

	private void eliminarRegistroSeleccionado() {
		int filaVista = tablaHistoria.getSelectedRow();
		if (filaVista < 0) {
			JOptionPane.showMessageDialog(this, "Selecciona primero un registro del historial.",
					"No hay registro seleccionado", JOptionPane.WARNING_MESSAGE);
			return;
		}

		int filaModelo = tablaHistoria.convertRowIndexToModel(filaVista);
		int idMovimiento = ((Number) modelo.getValueAt(filaModelo, 0)).intValue();
		int respuesta = JOptionPane.showConfirmDialog(this,
				"¿Quieres eliminar el registro seleccionado? El saldo se ajustará para deshacer esa operación.",
				"Confirmar eliminación", JOptionPane.YES_NO_OPTION);
		if (respuesta != JOptionPane.YES_OPTION) {
			return;
		}

		try {
			if (GestorBaseDatos.eliminarMovimiento(usuario, idMovimiento)) {
				cargarHistorial();
				actualizarEtiquetaSaldo();
			} else {
				JOptionPane.showMessageDialog(this,
						"No se puede eliminar el registro. Comprueba que el saldo permita deshacer la operación.",
						"No se ha eliminado", JOptionPane.WARNING_MESSAGE);
			}
		} catch (SQLException excepcion) {
			mostrarErrorBaseDatos(excepcion);
		}
	}

	//IAG (herramienta: ChatGPT)
	//ADAPTADO: Código adaptado para mostrar los detalles de la apuesta seleccionada en la tabla.
	private void mostrarDetalleSeleccionado() {
		int filaVista = tablaHistoria.getSelectedRow();
		if (filaVista < 0) {
			return;
		}
		int fila = tablaHistoria.convertRowIndexToModel(filaVista);
		JOptionPane.showMessageDialog(this,
				"Sección: " + modelo.getValueAt(fila, 1) + "\n" + "Actividad: " + modelo.getValueAt(fila, 2) + "\n"
						+ "Cuota: " + modelo.getValueAt(fila, 3) + "\n" + "Importe: " + modelo.getValueAt(fila, 4)
						+ " €\n" + "Retorno potencial: " + modelo.getValueAt(fila, 5) + " €\n" + "Retorno obtenido: "
						+ modelo.getValueAt(fila, 6) + " €\n" + "Estado: " + modelo.getValueAt(fila, 7) + "\n"
						+ "Fecha: " + modelo.getValueAt(fila, 8),
				"Detalle del registro", JOptionPane.INFORMATION_MESSAGE);
	}

	private void actualizarEtiquetaSaldo() {
		etiquetaSaldo.setText("Saldo actual: " + formatearDinero(usuario.obtenerSaldo()) + " €");
	}

	private void mostrarErrorBaseDatos(SQLException excepcion) {
		JOptionPane.showMessageDialog(this, excepcion.getMessage(), "Error de base de datos",
				JOptionPane.ERROR_MESSAGE);
	}

	private String crearMascaraContraseña(int longitud) {
		StringBuilder mascara = new StringBuilder();
		for (int indice = 0; indice < longitud; indice++) {
			mascara.append('*');
		}
		return mascara.toString();
	}

	private String formatearDinero(double importe) {
		return new DecimalFormat("0.00").format(importe);
	}

}
