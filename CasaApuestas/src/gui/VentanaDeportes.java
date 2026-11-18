package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import domain.OpcionApuesta;
import domain.MercadoPartidos;
import domain.Usuario;

public class VentanaDeportes extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final double MARGEN_OBJETIVO = 1.05;
    private static final Random ALEATORIO = new Random();
    private static final String[] SELECCIONES_FUTBOL = {"1", "X", "2"};
    private static final String[] SELECCIONES_TENIS = {"1", "2"};
    private static final String MENSAJE_CUPON_VACIO = "Todavía no has seleccionado ninguna apuesta.";

    private final transient Usuario usuario;

    private final transient List<MercadoPartidos> mercados;
    private final transient Map<String, OpcionApuesta> apuestasSeleccionadas;
    private final JTable tablaMercados;
    private final DefaultListModel<String> modeloCuponApuestas;
    private final JLabel etiquetaSeleccion;
    private final JLabel etiquetaCuotaCombinada;
    private final JTextField campoImporte;

    public VentanaDeportes(Usuario usuario) {
        super("Apuestas deportivas - " + usuario.obtenerNombreUsuario());
        this.usuario = usuario;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1080, 610);
        setMinimumSize(new Dimension(900, 520));
        setLocationRelativeTo(null);

        mercados = crearMercadosEjemplo();
        apuestasSeleccionadas = new LinkedHashMap<>();
        modeloCuponApuestas = new DefaultListModel<>();

        String[] columnas = {"PARTIDO", "1", "X", "2"};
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
        tablaMercados.getTableHeader().setFont(tablaMercados.getTableHeader().getFont()
                .deriveFont(Font.BOLD, 12.0f));
        tablaMercados.getTableHeader().setPreferredSize(new Dimension(0, 34));
        tablaMercados.getColumnModel().getColumn(0).setPreferredWidth(390);
        tablaMercados.getColumnModel().getColumn(0).setMinWidth(290);
        tablaMercados.getColumnModel().getColumn(0).setCellRenderer(new RepresentadorPartido());
        for (int columna = 1; columna <= 3; columna++) {
            tablaMercados.getColumnModel().getColumn(columna).setPreferredWidth(105);
            tablaMercados.getColumnModel().getColumn(columna)
                    .setCellRenderer(new RepresentadorCuotas(mercados, apuestasSeleccionadas));
        }

        //IAG (Claude) - MouseListener de la tabla de mercados
        //SIN CAMBIOS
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
                    int indiceSeleccion = mercado.obtenerNumeroSelecciones() == 2 && columnaVista == 3
                            ? 1 : columnaVista - 1;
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
    }

    private JPanel crearCabecera() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));

        JLabel titulo = new JLabel("Apuestas deportivas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 21.0f));

        JPanel panelTexto = new JPanel(new BorderLayout(0, 4));
        panelTexto.add(titulo, BorderLayout.NORTH);
        panel.add(panelTexto, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelCupon() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setPreferredSize(new Dimension(315, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Tu apuesta"),
                BorderFactory.createEmptyBorder(7, 8, 8, 8)));

        JLabel instrucciones = new JLabel("Selecciones añadidas");
        instrucciones.setFont(instrucciones.getFont().deriveFont(Font.BOLD));
        JList<String> listaApuestas = new JList<>(modeloCuponApuestas);
        listaApuestas.setVisibleRowCount(8);
        listaApuestas.setFixedCellHeight(42);

        //IAG (Claude) - Renderer personalizado de la lista de apuestas
        //ADAPTADO: Adaptación del código original para mejorar visualización y formato de la lista
        listaApuestas.setCellRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> lista, Object valor, int indice,
                    boolean estaSeleccionado, boolean celdaTieneFoco) {
                JLabel etiqueta = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, estaSeleccionado, celdaTieneFoco);
                etiqueta.setBorder(BorderFactory.createEmptyBorder(5, 7, 5, 7));
                if (MENSAJE_CUPON_VACIO.equals(valor)) {
                    etiqueta.setText("<html>" + MENSAJE_CUPON_VACIO + "</html>");
                    etiqueta.setForeground(new Color(115, 122, 132));
                    etiqueta.setBackground(lista.getBackground());
                    etiqueta.setFont(etiqueta.getFont().deriveFont(Font.ITALIC));
                    etiqueta.setEnabled(true);
                } else {
                    etiqueta.setText("<html>" + valor.toString().replace(" | ", "<br>") + "</html>");
                    etiqueta.setForeground(estaSeleccionado
                            ? lista.getSelectionForeground() : lista.getForeground());
                    etiqueta.setBackground(estaSeleccionado
                            ? lista.getSelectionBackground() : lista.getBackground());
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
        JButton botonCalcular = new JButton("Calcular posible retorno");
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
            OpcionApuesta nuevaOpcion = new OpcionApuesta(
                    mercado.obtenerDeporte(), mercado.obtenerEvento(), seleccion, mercado.obtenerCuota(indiceSeleccion));
            apuestasSeleccionadas.put(mercado.obtenerEvento(), nuevaOpcion);
            usuario.registrarSeleccionDeportiva();
            actualizarCupon("Selección añadida: " + mercado.obtenerEvento() + " · " + seleccion);
        }
        tablaMercados.repaint();
    }

    //IAG (Claude) - Actualización de las cuotas
    //ADAPTADO: Adaptación del código original para añadir los mensajes en el momento correcto
    private void actualizarCupon(String mensaje) {
        modeloCuponApuestas.clear();
        double cuotaCombinada = 1.0;
        if (apuestasSeleccionadas.isEmpty()) {
            modeloCuponApuestas.addElement(MENSAJE_CUPON_VACIO);
        }
        for (OpcionApuesta opcion : apuestasSeleccionadas.values()) {
            modeloCuponApuestas.addElement(opcion.obtenerEvento() + " | " + opcion.obtenerDeporte()
                    + " · " + opcion.obtenerSeleccion() + " @ " + formatearCuota(opcion.obtenerCuota()));
            cuotaCombinada *= opcion.obtenerCuota();
        }

        if (apuestasSeleccionadas.isEmpty()) {
            etiquetaCuotaCombinada.setText("Cuota combinada: —");
            etiquetaSeleccion.setText(mensaje == null
                    ? "Pulsa una cuota para añadir esa selección a tu apuesta." : mensaje);
        } else {
            etiquetaCuotaCombinada.setText("Cuota combinada: " + formatearCuota(cuotaCombinada));
            etiquetaSeleccion.setText(mensaje == null
                    ? "Selecciones en tu apuesta: " + apuestasSeleccionadas.size() : mensaje);
        }
    }

    //IAG (Claude) - Cálculo del retorno potencial
    //ADAPTADO: Adaptación del código original para mejorar las excepciones y el JOptionPane
    private void calcularRetornoPotencial() {
        if (apuestasSeleccionadas.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pulsa primero una o varias cuotas para añadir selecciones a tu apuesta.",
                    "No hay selecciones", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double importe = Double.parseDouble(campoImporte.getText().trim().replace(',', '.'));
            if (!Double.isFinite(importe) || importe <= 0.0) {
                throw new NumberFormatException("El importe debe ser positivo.");
            }

            double cuotaCombinada = 1.0;
            for (OpcionApuesta opcion : apuestasSeleccionadas.values()) {
                cuotaCombinada *= opcion.obtenerCuota();
            }
            double retornoPotencial = importe * cuotaCombinada;
            double beneficioPotencial = retornoPotencial - importe;

            JOptionPane.showMessageDialog(this,
                    "Número de selecciones: " + apuestasSeleccionadas.size() + "\n"
                    + "Importe: " + formatearDinero(importe) + " €\n"
                    + "Cuota combinada: " + formatearCuota(cuotaCombinada) + "\n"
                    + "Retorno bruto potencial: " + formatearDinero(retornoPotencial) + " €\n"
                    + "Beneficio potencial: " + formatearDinero(beneficioPotencial) + " €\n\n"
                    + "Demostración: no se registra ni se ejecuta una apuesta real.",
                    "Cálculo orientativo", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException excepcion) {
            JOptionPane.showMessageDialog(this, "Introduce un importe numérico mayor que cero.",
                    "Importe no válido", JOptionPane.ERROR_MESSAGE);
            campoImporte.requestFocusInWindow();
        }
    }

    
    private static List<MercadoPartidos> crearMercadosEjemplo() {
        List<MercadoPartidos> mercadosEjemplo = new ArrayList<>();
        mercadosEjemplo.add(crearMercadoFutbol("Athletic Club - Real Sociedad"));
        mercadosEjemplo.add(crearMercadoFutbol("Real Madrid - Barcelona"));
        mercadosEjemplo.add(crearMercadoFutbol("Atlético de Madrid - Villarreal"));
        mercadosEjemplo.add(crearMercadoTenis("Carlos Alcaraz - Jannik Sinner"));
        mercadosEjemplo.add(crearMercadoTenis("Paula Badosa - Aryna Sabalenka"));
        return mercadosEjemplo;
    }

    private static MercadoPartidos crearMercadoFutbol(String evento) {
        double[] pesos = {
                numeroAleatorioEntre(0.70, 1.30),
                numeroAleatorioEntre(0.70, 1.30),
                numeroAleatorioEntre(0.70, 1.30)
        };
        return new MercadoPartidos("Fútbol", evento, SELECCIONES_FUTBOL, calcularCuotasConMargen(pesos));
    }

    private static MercadoPartidos crearMercadoTenis(String evento) {
        double probabilidadPrimerJugador = numeroAleatorioEntre(0.38, 0.62);
        double[] probabilidades = {probabilidadPrimerJugador, 1.0 - probabilidadPrimerJugador};
        return new MercadoPartidos("Tenis", evento, SELECCIONES_TENIS, calcularCuotasConMargen(probabilidades));
    }

    private static double[] calcularCuotasConMargen(double[] probabilidadesBase) {
        double probabilidadTotal = 0.0;
        for (double probabilidad : probabilidadesBase) {
            probabilidadTotal += probabilidad;
        }

        double[] cuotas = new double[probabilidadesBase.length];
        for (int indice = 0; indice < probabilidadesBase.length; indice++) {
            double probabilidadNormalizada = probabilidadesBase[indice] / probabilidadTotal;
            double probabilidadImplicita = probabilidadNormalizada * MARGEN_OBJETIVO;
            cuotas[indice] = redondearDosDecimales(1.0 / probabilidadImplicita);
        }
        return cuotas;
    }

    private static double numeroAleatorioEntre(double minimo, double maximo) {
        return minimo + ALEATORIO.nextDouble() * (maximo - minimo);
    }

    private static double redondearDosDecimales(double valor) {
        return Math.round(valor * 100.0) / 100.0;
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

    private class RepresentadorPartido extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(
                JTable tabla, Object valor, boolean estaSeleccionado, boolean tieneFoco, int fila, int columna) {
            JLabel etiqueta = (JLabel) super.getTableCellRendererComponent(
                    tabla, valor, estaSeleccionado, tieneFoco, fila, columna);
            MercadoPartidos mercado = (MercadoPartidos) valor;
            etiqueta.setText(mercado.obtenerDeporte().toUpperCase() + "     " + mercado.obtenerEvento());
            etiqueta.setFont(etiqueta.getFont().deriveFont(Font.BOLD, 12.0f));
            etiqueta.setForeground(new Color(38, 48, 61));
            etiqueta.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));
            etiqueta.setToolTipText("Margen aproximado de este mercado: "
                    + formatearPorcentaje(mercado.obtenerMargenMercado())
                    + " (suma de 1/cuota = "
                    + new DecimalFormat("0.0000").format(mercado.obtenerSumaProbabilidades()) + ")");
            return etiqueta;
        }
    }
    //IAG (Claude) - Renderer de las celdas de cuotas
    //ADAPTADO: Adaptación del código original para mejorar el diseño de la tabla, calcular el índice de la selección y obtener la selección correspondiente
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
        public Component getTableCellRendererComponent(
                JTable tabla, Object valor, boolean estaSeleccionado, boolean tieneFoco, int fila, int columna) {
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

            int indiceSeleccion = mercado.obtenerNumeroSelecciones() == 2 && columna == 3
                    ? 1 : columna - 1;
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
