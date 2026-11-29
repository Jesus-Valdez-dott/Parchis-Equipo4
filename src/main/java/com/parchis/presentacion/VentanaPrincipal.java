package com.parchis.presentacion;

import com.parchis.presentacion.ui.Tema;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Ventana principal responsiva (mínimo 1024x640) con CardLayout
 * y transición de fundido cruzado de 250 ms al cambiar de pantalla.
 */
public class VentanaPrincipal extends JFrame implements IObservadorPartida {

    private static final long serialVersionUID = 1L;
    private static final int DURACION_FUNDIDO_MS = 250;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenedor = new JPanel(cardLayout);
    private final IModeloLectura modelo;
    private final PantallaInicioPanel panelInicio;
    private final PantallaConfiguracion panelConfiguracion;
    private final PantallaLobbyPanel panelLobby;
    private final CapaTransicion capaTransicion = new CapaTransicion();
    private String pantallaVisible = ModeloPresentacion.PANTALLA_INICIO;

    public VentanaPrincipal(IModeloLectura modelo, ControladorConfiguracion controlador) {
        super("Parchís P2P - Noche de Parchís");
        this.modelo = modelo;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 640));
        setSize(new Dimension(1280, 720));
        setLocationRelativeTo(null);
        setGlassPane(capaTransicion);

        this.panelInicio = new PantallaInicioPanel(controlador::solicitarConfiguracion);
        this.panelLobby = new PantallaLobbyPanel(controlador::salirDeLobby);
        this.panelConfiguracion = new PantallaConfiguracion(
                modelo,
                controlador,
                () -> cambiarConFundido(ModeloPresentacion.PANTALLA_INICIO),
                config -> {
                    panelLobby.actualizarResumen(config, modelo.getPuertoActivo());
                    cambiarConFundido(ModeloPresentacion.PANTALLA_LOBBY);
                });

        contenedor.add(panelInicio, ModeloPresentacion.PANTALLA_INICIO);
        contenedor.add(panelConfiguracion, ModeloPresentacion.PANTALLA_CONFIGURACION);
        contenedor.add(panelLobby, ModeloPresentacion.PANTALLA_LOBBY);

        setContentPane(contenedor);
        cardLayout.show(contenedor, ModeloPresentacion.PANTALLA_INICIO);
    }

    @Override
    public void actualizar() {
        Runnable tarea = () -> {
            String error = modelo.getMensajeError();
            if (error != null && !error.isBlank()) {
                return;
            }
            String destino = modelo.getPantallaActual();
            if (destino == null || destino.equals(pantallaVisible)) {
                return;
            }
            if (ModeloPresentacion.PANTALLA_CONFIGURACION.equals(destino)) {
                panelConfiguracion.mostrarFormulario();
                cambiarConFundido(ModeloPresentacion.PANTALLA_CONFIGURACION);
            } else if (ModeloPresentacion.PANTALLA_INICIO.equals(destino)) {
                cambiarConFundido(ModeloPresentacion.PANTALLA_INICIO);
            } else if (ModeloPresentacion.PANTALLA_LOBBY.equals(destino)) {
                panelLobby.actualizarResumen(modelo.getConfiguracionActiva(), modelo.getPuertoActivo());
                cambiarConFundido(ModeloPresentacion.PANTALLA_LOBBY);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    private void cambiarConFundido(String destino) {
        if (destino.equals(pantallaVisible)) {
            return;
        }
        pantallaVisible = destino;
        capaTransicion.iniciarFundido(() -> cardLayout.show(contenedor, destino));
    }

    public PantallaConfiguracion getPantallaConfiguracion() {
        return panelConfiguracion;
    }

    /**
     * Overlay alfa de 250 ms para suavizar los cambios de pantalla en CardLayout.
     */
    private static class CapaTransicion extends JPanel {

        private static final long serialVersionUID = 1L;
        private float alfa = 0f;
        private Timer timer;

        CapaTransicion() {
            setOpaque(false);
            setVisible(false);
        }

        void iniciarFundido(Runnable alMitad) {
            if (timer != null && timer.isRunning()) {
                timer.stop();
            }
            setVisible(true);
            final long inicio = System.currentTimeMillis();
            final boolean[] cambiado = {false};

            timer = new Timer(16, e -> {
                long transcurrido = System.currentTimeMillis() - inicio;
                float t = Math.min(1f, transcurrido / (float) DURACION_FUNDIDO_MS);
                if (t < 0.5f) {
                    alfa = t * 2f;
                } else {
                    if (!cambiado[0]) {
                        cambiado[0] = true;
                        alMitad.run();
                    }
                    alfa = (1f - t) * 2f;
                }
                repaint();
                if (t >= 1f) {
                    ((Timer) e.getSource()).stop();
                    alfa = 0f;
                    setVisible(false);
                }
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (alfa <= 0f) {
                return;
            }
            Graphics2D g = (Graphics2D) g0.create();
            int a = Math.max(0, Math.min(255, Math.round(alfa * 210)));
            g.setColor(new Color(Tema.FONDO.getRed(), Tema.FONDO.getGreen(), Tema.FONDO.getBlue(), a));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.dispose();
        }
    }
}
