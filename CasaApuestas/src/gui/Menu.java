package gui;

import java.awt.BorderLayout;

import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import domain.Usuario;

public class Menu extends JFrame {

    private static final long serialVersionUID = 1L;

	@SuppressWarnings("unused")
	private final transient Usuario usuario;

    public Menu(Usuario usuario) {
        super("Casa de apuestas - Menú principal");
        this.usuario = usuario;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(520, 330);
        setLocationRelativeTo(null);

        JLabel labelPrincipal = new JLabel("Sesión iniciada como: " + usuario.obtenerNombreUsuario(), JLabel.CENTER);
        labelPrincipal.setBorder(BorderFactory.createEmptyBorder(18, 10, 10, 10));
        labelPrincipal.setFont(labelPrincipal.getFont().deriveFont(16.0f));

        JButton botonDeportes = new JButton("Apuestas deportivas");
        JButton botonSlots = new JButton("Slots");
        JButton botonPerfil = new JButton("Perfil e historial");
        JButton botonSalir = new JButton("Cerrar sesión");

        botonDeportes.addActionListener(evento -> new VentanaDeportes(usuario).setVisible(true));
        botonSlots.addActionListener(evento -> new VentanaTragamonedas(usuario).setVisible(true));
        botonPerfil.addActionListener(evento -> new PerfilDialogo(this, usuario).setVisible(true));
        botonSalir.addActionListener(evento -> {
            int respuesta = JOptionPane.showConfirmDialog(
                    this, "¿Quieres cerrar la aplicación?", "Confirmar salida", JOptionPane.YES_NO_OPTION);
            if (respuesta == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        JPanel panelOpciones = new JPanel(new GridLayout(4, 1, 12, 12));
        panelOpciones.setBorder(BorderFactory.createEmptyBorder(20, 85, 25, 85));
        panelOpciones.add(botonDeportes);
        panelOpciones.add(botonSlots);
        panelOpciones.add(botonPerfil);
        panelOpciones.add(botonSalir);

        add(labelPrincipal, BorderLayout.NORTH);
        add(panelOpciones, BorderLayout.CENTER);
    }
    
}
