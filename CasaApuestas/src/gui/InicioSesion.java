package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import domain.Usuario;

public class InicioSesion extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextField campoNombreUsuario;
    private final JPasswordField campoContraseña;
    private transient Usuario usuarioAutenticado;

    public InicioSesion(java.awt.Frame ventanaPropietaria) {
        super(ventanaPropietaria, "Casa de apuestas - Inicio de sesión", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(430, 250);
        setResizable(false);
        setLocationRelativeTo(ventanaPropietaria);

        JLabel titulo = new JLabel("Bienvenido a la casa de apuestas", JLabel.CENTER);
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));
        titulo.setFont(titulo.getFont().deriveFont(17.0f));

        campoNombreUsuario = new JTextField(18);
        campoContraseña = new JPasswordField(18);

        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 8, 10));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        panelCampos.add(new JLabel("Usuario:"));
        panelCampos.add(campoNombreUsuario);
        panelCampos.add(new JLabel("Contraseña:"));
        panelCampos.add(campoContraseña);

        JButton botonInicioSesion = new JButton("Entrar");
        JButton botonCancelar = new JButton("Salir");
        botonInicioSesion.addActionListener(evento -> autenticar());
        botonCancelar.addActionListener(evento -> dispose());

        JPanel panelBotones = new JPanel();
        panelBotones.add(botonInicioSesion);
        panelBotones.add(botonCancelar);

        JLabel pista = new JLabel("Puedes elegir cualquier usuario y contraseña.", JLabel.CENTER);
        pista.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        add(titulo, BorderLayout.NORTH);
        add(panelCampos, BorderLayout.CENTER);
        JPanel panelSur = new JPanel(new BorderLayout());
        panelSur.add(panelBotones, BorderLayout.CENTER);
        panelSur.add(pista, BorderLayout.SOUTH);
        add(panelSur, BorderLayout.SOUTH);

        campoContraseña.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evento) {
                if (evento.getKeyCode() == KeyEvent.VK_ENTER) {
                    autenticar();
                }
            }
        });
        campoNombreUsuario.addActionListener(evento -> campoContraseña.requestFocusInWindow());
    }
    
    private void autenticar() {
        String nombreUsuario = campoNombreUsuario.getText().trim();
        String contraseña = new String(campoContraseña.getPassword());
        // IAG (Claude) - Validación del inicio de sesión
        // SIN CAMBIOS
        if (!nombreUsuario.isEmpty() && !contraseña.trim().isEmpty()) {
            usuarioAutenticado = new Usuario(nombreUsuario, contraseña.length());
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Introduce un usuario y una contraseña. Puedes elegir los que quieras.",
                    "Faltan datos de acceso",
                    JOptionPane.ERROR_MESSAGE);
            if (nombreUsuario.isEmpty()) {
                campoNombreUsuario.requestFocusInWindow();
            } else {
                campoContraseña.requestFocusInWindow();
            }
        }
    }

    public Usuario obtenerUsuarioAutenticado() {
        return usuarioAutenticado;
    }
    
}
