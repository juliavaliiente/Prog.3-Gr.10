package gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import domain.Usuario;

public class PerfilDialogo extends JDialog {

    private static final long serialVersionUID = 1L;

    public PerfilDialogo(java.awt.Frame ventanaPropietaria, Usuario usuario) {
        super(ventanaPropietaria, "Perfil e historial", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(560, 390);
        setLocationRelativeTo(ventanaPropietaria);

        JLabel etiquetaUsuario = new JLabel("Usuario: " + usuario.obtenerNombreUsuario());
        etiquetaUsuario.setBorder(BorderFactory.createEmptyBorder(12, 12, 5, 12));

        JLabel etiquetaContraseña = new JLabel(
                "Contraseña: " + crearMascaraContraseña(usuario.obtenerLongitudContraseña()));
        etiquetaContraseña.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));

        JPanel panelActividad = new JPanel(new GridLayout(2, 1, 4, 4));
        panelActividad.setBorder(BorderFactory.createTitledBorder("Actividad de esta sesión"));
        panelActividad.add(new JLabel("Selecciones deportivas añadidas: "
                + usuario.obtenerSeleccionesDeportivasAñadidas()));
        panelActividad.add(new JLabel("Tiradas de slots: " + usuario.obtenerTiradasDeSlots()));

        JLabel tituloHistorial = new JLabel("Historial de apuestas y slots");
        tituloHistorial.setFont(tituloHistorial.getFont().deriveFont(java.awt.Font.BOLD, 15.0f));
        tituloHistorial.setBorder(BorderFactory.createEmptyBorder(0, 12, 10, 12));

        JPanel panelCabecera = new JPanel();
        panelCabecera.setLayout(new javax.swing.BoxLayout(panelCabecera, javax.swing.BoxLayout.Y_AXIS));
        panelCabecera.add(etiquetaUsuario);
        panelCabecera.add(etiquetaContraseña);
        panelCabecera.add(panelActividad);
        panelCabecera.add(tituloHistorial);

        String[] columnas = {"Sección", "Actividad", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        modelo.addRow(new Object[] {"Deportes", "Alcaraz - Sinner (1)", "Ejemplo"});
        modelo.addRow(new Object[] {"Slots", "CEREZA - LIMÓN - 7", "Ejemplo"});

        JTable tablaHistoria = new JTable(modelo);
        tablaHistoria.setRowHeight(25);

        add(panelCabecera, BorderLayout.NORTH);
        add(new JScrollPane(tablaHistoria), BorderLayout.CENTER);
    }

    private String crearMascaraContraseña(int longitud) {
        StringBuilder mascara = new StringBuilder();
        for (int indice = 0; indice < longitud; indice++) {
            mascara.append('*');
        }
        return mascara.toString();
    }

}
