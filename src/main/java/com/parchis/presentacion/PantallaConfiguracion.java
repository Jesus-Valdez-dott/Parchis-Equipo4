package com.parchis.presentacion;

import com.parchis.dominio.ConfiguracionPartida;
import com.parchis.presentacion.ui.BannerMensaje;
import com.parchis.presentacion.ui.BotonPrimario;
import com.parchis.presentacion.ui.BotonSecundario;
import com.parchis.presentacion.ui.IconosJuego;
import com.parchis.presentacion.ui.IndicadorCarga;
import com.parchis.presentacion.ui.PanelFondo;
import com.parchis.presentacion.ui.Stepper;
import com.parchis.presentacion.ui.TarjetaOpcion;
import com.parchis.presentacion.ui.Tema;
import com.parchis.presentacion.ui.VistaPreviaTablero;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Pantalla de Configuración de Partida (CU-01) rediseñada.
 * Implementa IObservadorPartida, lee estado únicamente vía IModeloLectura
 * y delega las acciones al ControladorConfiguracion.
 */
public class PantallaConfiguracion extends PanelFondo implements IObservadorPartida {

    private static final long serialVersionUID = 1L;

    private final IModeloLectura modelo;
    private final ControladorConfiguracion controlador;
    private final Runnable alMostrarInicio;
    private final Consumer<ConfiguracionPartida> alMostrarLobby;

    private final BannerMensaje banner = new BannerMensaje();
    private final Stepper stepperFichas = new Stepper(3, 6, 4);
    private final Stepper stepperSeguras = new Stepper(1, 5, 3);
    private final Stepper stepperDado = new Stepper(1, 6, 5);
    private final MiniFilaFichas miniFichas = new MiniFilaFichas(4);
    private final VistaPreviaTablero vistaPrevia = new VistaPreviaTablero();

    private final JPanel panelAvanzado = new JPanel(new BorderLayout(12, 4));
    private final JButton btnToggleAvanzado = crearChipBoton("Opciones avanzadas  >");
    private final JTextField txtPuerto = new JTextField("5000", 8);
    private final JLabel lblErrorPuerto = new JLabel(" ");
    private boolean avanzadoAbierto = false;

    private final BotonSecundario btnCancelar = new BotonSecundario("Cancelar");
    private final BotonPrimario btnConfirmar = new BotonPrimario("Crear partida", IconosJuego.Tipo.PUERTA);
    private final IndicadorCarga indicadorCarga = new IndicadorCarga();

    // Efecto de confeti al crear sala con éxito
    private final List<Confeti> confetis = new ArrayList<>();
    private final Timer timerConfeti;
    private boolean cargando = false;

    public PantallaConfiguracion(
            IModeloLectura modelo,
            ControladorConfiguracion controlador,
            Runnable alMostrarInicio,
            Consumer<ConfiguracionPartida> alMostrarLobby) {
        this.modelo = modelo;
        this.controlador = controlador;
        this.alMostrarInicio = alMostrarInicio;
        this.alMostrarLobby = alMostrarLobby;

        setLayout(new BorderLayout());

        timerConfeti = new Timer(16, e -> {
            for (Confeti c : confetis) {
                c.actualizar();
            }
            repaint();
        });

        construirInterfaz();
        registrarEventos();
        registrarAtajosTeclado();
        sincronizarVistaPrevia();
    }

    private void construirInterfaz() {
        JPanel envoltorio = new JPanel(new GridBagLayout());
        envoltorio.setOpaque(false);
        envoltorio.setBorder(BorderFactory.createEmptyBorder(20, 32, 20, 32));

        JPanel contenedor = new JPanel();
        contenedor.setOpaque(false);
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));
        contenedor.setMaximumSize(new Dimension(1000, 680));

        // Encabezado
        TituloEstilizado lblTitulo = new TituloEstilizado("Configuración de la partida");
        lblTitulo.setAlignmentX(CENTER_ALIGNMENT);
        JLabel lblSub = new JLabel("Ajusta las reglas antes de abrir la sala", SwingConstants.CENTER);
        lblSub.setFont(Tema.subtitulo().deriveFont(18f));
        lblSub.setForeground(Tema.TEXTO_SUAVE);
        lblSub.setAlignmentX(CENTER_ALIGNMENT);

        banner.setAlignmentX(CENTER_ALIGNMENT);

        contenedor.add(lblTitulo);
        contenedor.add(Box.createVerticalStrut(4));
        contenedor.add(lblSub);
        contenedor.add(Box.createVerticalStrut(12));
        contenedor.add(banner);
        contenedor.add(Box.createVerticalStrut(12));

        // Cuerpo de 2 columnas
        JPanel columnas = new JPanel(new GridBagLayout());
        columnas.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // Columna izquierda (formulario)
        JPanel colIzq = new JPanel();
        colIzq.setOpaque(false);
        colIzq.setLayout(new BoxLayout(colIzq, BoxLayout.Y_AXIS));

        TarjetaOpcion tFichas = new TarjetaOpcion(
                IconosJuego.Tipo.FICHA,
                "Fichas por jugador",
                "Entre 3 y 6 · por defecto 4",
                stepperFichas,
                miniFichas);
        TarjetaOpcion tSeguras = new TarjetaOpcion(
                IconosJuego.Tipo.ESCUDO,
                "Casillas seguras por ala",
                "Entre 1 y 5 · por defecto 3",
                stepperSeguras);
        TarjetaOpcion tDado = new TarjetaOpcion(
                IconosJuego.Tipo.DADO,
                "Número para salir de casa",
                "Entre 1 y 6 · por defecto 5",
                stepperDado);

        // Enlace restablecer + opciones avanzadas
        JPanel filaExtras = new JPanel(new BorderLayout());
        filaExtras.setOpaque(false);
        filaExtras.setMaximumSize(new Dimension(600, 36));

        JButton btnRestablecer = crearChipBoton("Restablecer valores");
        btnRestablecer.addActionListener(e -> restablecerValores());

        filaExtras.add(btnToggleAvanzado, BorderLayout.WEST);
        filaExtras.add(btnRestablecer, BorderLayout.EAST);

        construirPanelAvanzado();

        colIzq.add(tFichas);
        colIzq.add(Box.createVerticalStrut(12));
        colIzq.add(tSeguras);
        colIzq.add(Box.createVerticalStrut(12));
        colIzq.add(tDado);
        colIzq.add(Box.createVerticalStrut(10));
        colIzq.add(filaExtras);
        colIzq.add(Box.createVerticalStrut(6));
        colIzq.add(panelAvanzado);

        gbc.gridx = 0;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 0, 0, 20);
        columnas.add(colIzq, gbc);

        // Columna derecha (vista previa)
        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 0);
        columnas.add(vistaPrevia, gbc);

        contenedor.add(columnas);
        contenedor.add(Box.createVerticalStrut(18));

        // Barra inferior centrada
        JPanel barraAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        barraAcciones.setOpaque(false);
        btnCancelar.setPreferredSize(new Dimension(200, 56));
        btnConfirmar.setPreferredSize(new Dimension(250, 58));
        indicadorCarga.setPreferredSize(new Dimension(250, 58));
        indicadorCarga.setVisible(false);

        barraAcciones.add(btnCancelar);
        barraAcciones.add(btnConfirmar);
        barraAcciones.add(indicadorCarga);
        contenedor.add(barraAcciones);

        GridBagConstraints gbcRoot = new GridBagConstraints();
        gbcRoot.fill = GridBagConstraints.BOTH;
        gbcRoot.weightx = 1.0;
        gbcRoot.weighty = 1.0;
        envoltorio.add(contenedor, gbcRoot);
        add(envoltorio, BorderLayout.CENTER);
    }

    private void construirPanelAvanzado() {
        panelAvanzado.setOpaque(false);
        panelAvanzado.setVisible(false);
        panelAvanzado.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        panelAvanzado.setMaximumSize(new Dimension(600, 68));

        JLabel lblPuerto = new JLabel("Puerto TCP (1024–65535):");
        lblPuerto.setFont(Tema.ayuda().deriveFont(14f));
        lblPuerto.setForeground(Tema.TEXTO_CLARO);

        txtPuerto.setFont(Tema.etiqueta());
        txtPuerto.setForeground(Tema.TEXTO_CLARO);
        txtPuerto.setBackground(new Color(0x2A, 0x10, 0x33));
        txtPuerto.setCaretColor(Tema.DORADO_HOVER);
        txtPuerto.setHorizontalAlignment(SwingConstants.CENTER);
        txtPuerto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.DORADO_OSC, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        lblErrorPuerto.setFont(Tema.ayuda());
        lblErrorPuerto.setForeground(Tema.ERROR);

        panelAvanzado.add(lblPuerto, BorderLayout.WEST);
        panelAvanzado.add(txtPuerto, BorderLayout.CENTER);
        panelAvanzado.add(lblErrorPuerto, BorderLayout.SOUTH);
    }

    private void registrarEventos() {
        stepperFichas.agregarOyente(v -> {
            miniFichas.setCantidad(v);
            sincronizarVistaPrevia();
        });
        stepperSeguras.agregarOyente(v -> sincronizarVistaPrevia());
        stepperDado.agregarOyente(v -> sincronizarVistaPrevia());

        btnToggleAvanzado.addActionListener(e -> {
            avanzadoAbierto = !avanzadoAbierto;
            panelAvanzado.setVisible(avanzadoAbierto);
            btnToggleAvanzado.setText(avanzadoAbierto ? "Opciones avanzadas  v" : "Opciones avanzadas  >");
            revalidate();
            repaint();
        });

        txtPuerto.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { validarPuertoEnVivo(); }
            @Override public void removeUpdate(DocumentEvent e) { validarPuertoEnVivo(); }
            @Override public void changedUpdate(DocumentEvent e) { validarPuertoEnVivo(); }
        });

        btnCancelar.addActionListener(e -> onClickCancelar());
        btnConfirmar.addActionListener(e -> onClickConfirmar());
    }

    private void registrarAtajosTeclado() {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancelar");
        getActionMap().put("cancelar", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!cargando) {
                    onClickCancelar();
                }
            }
        });
    }

    private void sincronizarVistaPrevia() {
        vistaPrevia.actualizarParametros(
                stepperFichas.getValor(),
                stepperSeguras.getValor(),
                stepperDado.getValor());
    }

    private void restablecerValores() {
        stepperFichas.setValor(4);
        stepperSeguras.setValor(3);
        stepperDado.setValor(5);
        txtPuerto.setText("5000");
        banner.ocultar();
        sincronizarVistaPrevia();
    }

    private boolean validarPuertoEnVivo() {
        String txt = txtPuerto.getText().trim();
        try {
            int p = Integer.parseInt(txt);
            if (p < 1024 || p > 65535) {
                marcarPuertoInvalido("Debe estar entre 1024 y 65535.");
                return false;
            }
            txtPuerto.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.DORADO_OSC, 1),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)));
            lblErrorPuerto.setText(" ");
            return true;
        } catch (NumberFormatException ex) {
            marcarPuertoInvalido("Ingresa un número de puerto válido.");
            return false;
        }
    }

    private void marcarPuertoInvalido(String motivo) {
        txtPuerto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.ERROR, 2),
                BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        lblErrorPuerto.setText(motivo);
    }

    public void mostrarFormulario() {
        banner.ocultar();
        setEstadoCargando(false);
    }

    public void onClickConfirmar() {
        if (cargando) {
            return;
        }
        int puerto;
        try {
            puerto = Integer.parseInt(txtPuerto.getText().trim());
        } catch (NumberFormatException ex) {
            if (!avanzadoAbierto) {
                btnToggleAvanzado.doClick();
            }
            marcarPuertoInvalido("Puerto inválido.");
            mostrarError("El puerto TCP debe ser un número entero entre 1024 y 65535.");
            txtPuerto.requestFocusInWindow();
            return;
        }

        if (puerto < 1024 || puerto > 65535) {
            if (!avanzadoAbierto) {
                btnToggleAvanzado.doClick();
            }
            marcarPuertoInvalido("Debe estar entre 1024 y 65535.");
            mostrarError("El puerto TCP " + puerto + " está fuera de rango (1024–65535).");
            txtPuerto.requestFocusInWindow();
            return;
        }

        int fichas = stepperFichas.getValor();
        int seguras = stepperSeguras.getValor();
        int dado = stepperDado.getValor();

        banner.ocultar();
        setEstadoCargando(true);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controlador.confirmarConfiguracion(fichas, seguras, dado, puerto);
                return null;
            }

            @Override
            protected void done() {
                setEstadoCargando(false);
            }
        }.execute();
    }

    public void onClickCancelar() {
        if (!cargando) {
            banner.ocultar();
            controlador.cancelarConfiguracion();
        }
    }

    @Override
    public void actualizar() {
        Runnable tarea = () -> {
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
        };
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    public void mostrarError(String mensaje) {
        setEstadoCargando(false);
        banner.mostrar(BannerMensaje.Tipo.ERROR, mensaje);
        if (modelo.isErrorRed()) {
            if (!avanzadoAbierto) {
                btnToggleAvanzado.doClick();
            }
            txtPuerto.requestFocusInWindow();
        }
    }

    public void mostrarLobby(ConfiguracionPartida config) {
        lanzarConfetiYTransicionar(() -> alMostrarLobby.accept(config));
    }

    public void mostrarInicio() {
        alMostrarInicio.run();
    }

    private void setEstadoCargando(boolean estado) {
        this.cargando = estado;
        stepperFichas.setEnabled(!estado);
        stepperSeguras.setEnabled(!estado);
        stepperDado.setEnabled(!estado);
        txtPuerto.setEnabled(!estado);
        btnCancelar.setEnabled(!estado);
        btnConfirmar.setVisible(!estado);
        if (estado) {
            indicadorCarga.iniciar("Abriendo sala…");
        } else {
            indicadorCarga.detener();
        }
    }

    private void lanzarConfetiYTransicionar(Runnable despues) {
        confetis.clear();
        Random rnd = new Random();
        Color[] cols = {Tema.ROJO, Tema.AZUL, Tema.VERDE, Tema.AMARILLO, Tema.DORADO_HOVER};
        int w = Math.max(800, getWidth());
        for (int i = 0; i < 36; i++) {
            confetis.add(new Confeti(
                    rnd.nextInt(w),
                    -10 - rnd.nextInt(80),
                    cols[i % cols.length],
                    3 + rnd.nextDouble() * 4));
        }
        timerConfeti.start();
        Timer fin = new Timer(520, e -> {
            timerConfeti.stop();
            confetis.clear();
            repaint();
            despues.run();
        });
        fin.setRepeats(false);
        fin.start();
    }

    @Override
    protected void paintChildren(Graphics g0) {
        super.paintChildren(g0);
        if (!confetis.isEmpty()) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            for (Confeti c : confetis) {
                g.setColor(c.color);
                g.fill(new Ellipse2D.Double(c.x, c.y, 11, 11));
            }
            g.dispose();
        }
    }

    private static JButton crearChipBoton(String texto) {
        JButton btn = new JButton(texto) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                Tema.suavizar(g);
                boolean hover = getModel().isRollover();
                g.setColor(hover
                        ? new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 45)
                        : Tema.TARJETA_FONDO);
                g.fill(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 16, 16));
                g.setColor(hover ? Tema.DORADO_HOVER : new Color(Tema.DORADO.getRed(), Tema.DORADO.getGreen(), Tema.DORADO.getBlue(), 150));
                g.setStroke(new BasicStroke(1.2f));
                g.draw(new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 16, 16));
                g.dispose();
                super.paintComponent(g0);
            }
        };
        btn.setFont(Tema.ayuda().deriveFont(13f));
        btn.setForeground(Tema.DORADO_HOVER);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(true);
        btn.setOpaque(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static class TituloEstilizado extends JComponent {

        private static final long serialVersionUID = 1L;
        private final String texto;

        TituloEstilizado(String texto) {
            this.texto = texto;
            setPreferredSize(new Dimension(760, 58));
            setMaximumSize(new Dimension(760, 58));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            g.setFont(Tema.tituloPrincipal());
            int w = getWidth();
            int ancho = g.getFontMetrics().stringWidth(texto);
            int tx = (w - ancho) / 2;
            int ty = 44;

            TextLayout tl = new TextLayout(texto, g.getFont(), g.getFontRenderContext());
            Shape contorno = tl.getOutline(AffineTransform.getTranslateInstance(tx, ty));

            Graphics2D gs = (Graphics2D) g.create();
            gs.translate(0, 4);
            gs.setColor(new Color(0, 0, 0, 130));
            gs.fill(contorno);
            gs.dispose();

            g.setColor(new Color(0x4E, 0x28, 0x06));
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(contorno);

            g.setColor(Tema.DORADO_HOVER);
            g.fill(contorno);
            g.dispose();
        }
    }

    private static class MiniFilaFichas extends JPanel {

        private static final long serialVersionUID = 1L;
        private int cantidad;

        MiniFilaFichas(int inicial) {
            this.cantidad = inicial;
            setOpaque(false);
            setPreferredSize(new Dimension(180, 20));
            setMaximumSize(new Dimension(180, 20));
        }

        void setCantidad(int cantidad) {
            this.cantidad = cantidad;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.suavizar(g);
            Color[] cols = {Tema.ROJO, Tema.AZUL, Tema.VERDE, Tema.AMARILLO, Tema.DORADO_HOVER, Tema.EXITO};
            for (int i = 0; i < cantidad; i++) {
                g.setColor(cols[i % cols.length]);
                g.fill(new Ellipse2D.Double(i * 22, 2, 15, 15));
                g.setColor(new Color(255, 255, 255, 110));
                g.fill(new Ellipse2D.Double(i * 22 + 4, 5, 4, 4));
            }
            g.dispose();
        }
    }

    private static class Confeti {
        double x;
        double y;
        final Color color;
        final double velY;

        Confeti(double x, double y, Color color, double velY) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.velY = velY;
        }

        void actualizar() {
            y += velY;
        }
    }
}
