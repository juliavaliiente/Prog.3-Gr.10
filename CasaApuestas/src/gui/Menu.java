package gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import domain.Usuario;

public class Menu extends JFrame {

	private static final long serialVersionUID = 1L;

	private final transient Usuario usuario;

	public Menu(Usuario usuario) {
		super("Casa de apuestas - Menú principal");
		this.usuario = usuario;
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setSize(760, 500);
		setMinimumSize(new java.awt.Dimension(650, 420));
		setLocationRelativeTo(null);

		JLabel labelPrincipal = new JLabel("Sesión iniciada como: " + usuario.obtenerNombreUsuario(), JLabel.CENTER);
		labelPrincipal.setBorder(BorderFactory.createEmptyBorder(18, 10, 10, 10));
		labelPrincipal.setFont(labelPrincipal.getFont().deriveFont(Font.BOLD, 18.0f));

		JButton botonDeportes = crearAcceso("Apuestas deportivas", "balon.png");
		JButton botonSlots = crearAcceso("Slots", "slots.png");
		botonDeportes.addActionListener(evento -> new VentanaDeportes(this.usuario).setVisible(true));
		botonSlots.addActionListener(evento -> new VentanaTragamonedas(this.usuario).setVisible(true));

		JPanel panelOpciones = new JPanel(new GridLayout(1, 2, 22, 22));
		panelOpciones.setBorder(BorderFactory.createEmptyBorder(25, 30, 30, 30));
		panelOpciones.add(botonDeportes);
		panelOpciones.add(botonSlots);

		add(labelPrincipal, BorderLayout.NORTH);
		add(panelOpciones, BorderLayout.CENTER);
	}

	private JButton crearAcceso(String texto, String imagen) {
		JButton boton = new JButton(texto, UtilImagenes.cargarIcono(imagen, 210, 210));
		boton.setVerticalTextPosition(SwingConstants.BOTTOM);
		boton.setHorizontalTextPosition(SwingConstants.CENTER);
		boton.setIconTextGap(14);
		boton.setFont(boton.getFont().deriveFont(Font.BOLD, 19.0f));
		boton.setFocusPainted(false);
		boton.setBorder(
				BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new java.awt.Color(205, 211, 220), 2),
						BorderFactory.createEmptyBorder(12, 12, 12, 12)));
		return boton;
	}

}