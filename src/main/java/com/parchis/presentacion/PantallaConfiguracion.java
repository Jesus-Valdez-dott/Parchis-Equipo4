package com.parchis.presentacion;

import com.parchis.dominio.ConfiguracionPartida;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 * Pantalla 2 (CONFIGURACION) e implementadora de IObservadorPartida para CU-01.
 */
public class PantallaConfiguracion extends JPanel implements IObservadorPartida {

    private static final long serialVersionUID = 1L;

    private final IModeloLectura modelo;
    private final ControladorConfiguracion controlador;
    private final Runnable alMostrarInicio;
    private final java.util.function.Consumer<ConfiguracionPartida> alMostrarLobby;
    private final java.util.function.BiConsumer<String, Boolean> alMostrarError;

    private final SelectorParametro selectorFichas = new SelectorParametro("Fichas por jugador", 4, 1, 8);
    private final SelectorParametro selectorSeguras = new SelectorParametro("Casillas seguras por ala", 3, 0, 7);
    private final SelectorParametro selectorDado = new SelectorParametro("Dado de salida", 5, 0, 8);
    private final JTextField txtPuerto = new JTextField("5000");

    private final EstiloStoryboard.BotonRedondeado btnCancelar =
            new EstiloStoryboard.BotonRedondeado("Cancelar", EstiloStoryboard.ROJO_CANCELAR, Color.WHITE, 12, 14, false);
    private final EstiloStoryboard.BotonRedondeado btnConfirmar =
            new EstiloStoryboard.BotonRedondeado("Confirmar", EstiloStoryboard.VERDE_CONFIRMAR, Color.BLACK, 12, 14, false);

    public PantallaConfiguracion(
            IModeloLectura modelo,
            ControladorConfiguracion controlador,
            Runnable alMostrarInicio,
            java.util.function.Consumer<ConfiguracionPartida> alMostrarLobby,
            java.util.function.BiConsumer<String, Boolean> alMostrarError) {
        this.modelo = modelo;
        this.controlador = controlador;
        this.alMostrarInicio = alMostrarInicio;
        this.alMostrarLobby = alMostrarLobby;
        this.alMostrarError = alMostrarError;

        setLayout(null);
        setBackground(EstiloStoryboard.FONDO);

        selectorFichas.setBounds(290, 220, 700, 72);
        selectorSeguras.setBounds(290, 312, 700, 72);
        selectorDado.setBounds(290, 404, 700, 72);

        JPanel panelPuerto = new JPanel(null) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                EstiloStoryboard.suavizar(g);
                g.setColor(new Color(0x47, 0x2A, 0x4A));
                g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g.dispose();
            }
        };
        panelPuerto.setOpaque(false);
        panelPuerto.setBounds(530, 502, 220, 40);

        JLabel lblPuerto = new JLabel("Puerto TCP:");
        lblPuerto.setFont(EstiloStoryboard.fuenteTexto(14, false));
        lblPuerto.setForeground(EstiloStoryboard.TEXTO_GRIS);
        lblPuerto.setBounds(18, 8, 95, 24);

        txtPuerto.setBounds(118, 6, 86, 28);
        txtPuerto.setFont(EstiloStoryboard.fuenteTexto(15, true));
        txtPuerto.setForeground(Color.WHITE);
        txtPuerto.setBackground(new Color(0x2F, 0x16, 0x33));
        txtPuerto.setCaretColor(Color.WHITE);
        txtPuerto.setHorizontalAlignment(SwingConstants.CENTER);
        txtPuerto.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        panelPuerto.add(lblPuerto);
        panelPuerto.add(txtPuerto);

        btnCancelar.setBounds(56, 616, 125, 42);
        btnConfirmar.setBounds(1099, 616, 125, 42);

        btnCancelar.addActionListener(e -> onClickCancelar());
        btnConfirmar.addActionListener(e -> onClickConfirmar());

        add(selectorFichas);
        add(selectorSeguras);
        add(selectorDado);
        add(panelPuerto);
        add(btnCancelar);
        add(btnConfirmar);
    }

    public void onClickConfirmar() {
        int puerto;
        try {
            puerto = Integer.parseInt(txtPuerto.getText().trim());
        } catch (NumberFormatException ex) {
            mostrarError("El puerto TCP debe ser un número entero válido (ej. 5000).");
            return;
        }
        controlador.confirmarConfiguracion(
                selectorFichas.getValor(),
                selectorSeguras.getValor(),
                selectorDado.getValor(),
                puerto);
    }

    public void onClickCancelar() {
        controlador.cancelarConfiguracion();
    }

    @Override
    public void actualizar() {
        String error = modelo.getMensajeError();
        if (error != null && !error.isBlank()) {
            mostrarError(error);
            return;
        }
        String pantalla = modelo.getPantallaActual();
        if (ModeloPresentacion.PANTALLA_LOBBY.equals(pantalla)) {
            mostrarLobby(modelo.getConfiguracionActiva());
        } else if (ModeloPresentacion.PANTALLA_INICIO.equals(pantalla)) {
            mostrarInicio();
        }
    }

    public void mostrarLobby(ConfiguracionPartida config) {
        alMostrarLobby.accept(config);
    }

    public void mostrarInicio() {
        alMostrarInicio.run();
    }

    public void mostrarError(String motivo) {
        alMostrarError.accept(motivo, modelo.isErrorRed());
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        EstiloStoryboard.suavizar(g);
        g.setFont(EstiloStoryboard.fuenteTitulo(46));
        g.setColor(EstiloStoryboard.DORADO_TITULO);
        FontMetrics fm = g.getFontMetrics();
        String l1 = "CONFIGURACIÓN";
        String l2 = "DE LA PARTIDA";
        g.drawString(l1, (getWidth() - fm.stringWidth(l1)) / 2, 92);
        g.drawString(l2, (getWidth() - fm.stringWidth(l2)) / 2, 146);
        g.dispose();
    }

    /**
     * Barra dorada con etiqueta superior, botón circular '<', valor central y botón '>'.
     */
    private static class SelectorParametro extends JPanel {

        private static final long serialVersionUID = 1L;
        private final int min;
        private final int max;
        private int valor;
        private final JLabel lblValor = new JLabel("", SwingConstants.CENTER);

        SelectorParametro(String titulo, int valorInicial, int min, int max) {
            this.valor = valorInicial;
            this.min = min;
            this.max = max;
            setLayout(null);
            setOpaque(false);

            JLabel lblTitulo = new JLabel(titulo);
            lblTitulo.setFont(EstiloStoryboard.fuenteTexto(12, true));
            lblTitulo.setForeground(EstiloStoryboard.TEXTO_OSCURO);
            lblTitulo.setBounds(16, 8, 360, 18);

            BotonFlecha btnMenos = new BotonFlecha("<");
            btnMenos.setBounds(14, 30, 28, 28);
            btnMenos.addActionListener(e -> cambiar(-1));

            lblValor.setText(String.valueOf(valor));
            lblValor.setFont(EstiloStoryboard.fuenteTexto(24, true));
            lblValor.setForeground(EstiloStoryboard.TEXTO_OSCURO);
            lblValor.setBounds(290, 22, 120, 38);

            BotonFlecha btnMas = new BotonFlecha(">");
            btnMas.setBounds(658, 30, 28, 28);
            btnMas.addActionListener(e -> cambiar(1));

            add(lblTitulo);
            add(btnMenos);
            add(lblValor);
            add(btnMas);
        }

        private void cambiar(int delta) {
            int nuevo = valor + delta;
            if (nuevo >= min && nuevo <= max) {
                valor = nuevo;
                lblValor.setText(String.valueOf(valor));
            }
        }

        int getValor() {
            return valor;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            EstiloStoryboard.suavizar(g);
            g.setColor(EstiloStoryboard.DORADO_BARRA);
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 18, 18));
            g.dispose();
            super.paintComponent(g0);
        }
    }

    private static class BotonFlecha extends JButton {

        private static final long serialVersionUID = 1L;

        BotonFlecha(String texto) {
            super(texto);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            EstiloStoryboard.suavizar(g);
            g.setColor(getModel().isPressed() ? new Color(0xE0, 0xE0, 0xE0) : Color.WHITE);
            g.fill(new Ellipse2D.Double(0, 0, getWidth() - 1, getHeight() - 1));
            g.setFont(EstiloStoryboard.fuenteTexto(15, true));
            g.setColor(EstiloStoryboard.TEXTO_OSCURO);
            FontMetrics fm = g.getFontMetrics();
            int tx = (getWidth() - fm.stringWidth(getText())) / 2;
            int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g.drawString(getText(), tx, ty);
            g.dispose();
        }
    }
}
