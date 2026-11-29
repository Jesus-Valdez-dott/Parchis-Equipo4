package com.parchis.presentacion;

import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Ventana principal de 1280x720 con CardLayout y overlay modal para errores.
 */
public class VentanaPrincipal extends JFrame implements IObservadorPartida {

    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenedor = new JPanel(cardLayout);
    private final IModeloLectura modelo;
    private final PantallaInicioPanel panelInicio;
    private final PantallaConfiguracion panelConfiguracion;
    private final PantallaLobbyPanel panelLobby;
    private final ModalErrorOverlay modalOverlay;

    public VentanaPrincipal(IModeloLectura modelo, ControladorConfiguracion controlador) {
        super("Parchís P2P - Configurar Partida (CU-01)");
        this.modelo = modelo;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1280, 720));
        setResizable(false);
        setLocationRelativeTo(null);

        this.modalOverlay = new ModalErrorOverlay(controlador::limpiarError);
        setGlassPane(modalOverlay);

        this.panelInicio = new PantallaInicioPanel(controlador::solicitarConfiguracion);
        this.panelLobby = new PantallaLobbyPanel(controlador::salirDeLobby);
        this.panelConfiguracion = new PantallaConfiguracion(
                modelo,
                controlador,
                () -> cardLayout.show(contenedor, ModeloPresentacion.PANTALLA_INICIO),
                config -> {
                    panelLobby.actualizarResumen(config, modelo.getPuertoActivo());
                    cardLayout.show(contenedor, ModeloPresentacion.PANTALLA_LOBBY);
                },
                (motivo, esErrorRed) -> {
                    if (esErrorRed) {
                        modalOverlay.mostrar("Error de Red (TCP)", motivo, "Aceptar");
                    } else {
                        modalOverlay.mostrar("Error de Validación", motivo, "Corregir");
                    }
                });

        contenedor.add(panelInicio, ModeloPresentacion.PANTALLA_INICIO);
        contenedor.add(panelConfiguracion, ModeloPresentacion.PANTALLA_CONFIGURACION);
        contenedor.add(panelLobby, ModeloPresentacion.PANTALLA_LOBBY);

        setContentPane(contenedor);
        cardLayout.show(contenedor, ModeloPresentacion.PANTALLA_INICIO);
    }

    @Override
    public void actualizar() {
        String error = modelo.getMensajeError();
        if (error == null || error.isBlank()) {
            modalOverlay.ocultar();
        }
        String pantalla = modelo.getPantallaActual();
        if (ModeloPresentacion.PANTALLA_CONFIGURACION.equals(pantalla)) {
            cardLayout.show(contenedor, ModeloPresentacion.PANTALLA_CONFIGURACION);
        } else if (ModeloPresentacion.PANTALLA_INICIO.equals(pantalla)) {
            cardLayout.show(contenedor, ModeloPresentacion.PANTALLA_INICIO);
        } else if (ModeloPresentacion.PANTALLA_LOBBY.equals(pantalla)) {
            panelLobby.actualizarResumen(modelo.getConfiguracionActiva(), modelo.getPuertoActivo());
            cardLayout.show(contenedor, ModeloPresentacion.PANTALLA_LOBBY);
        }
    }

    public PantallaConfiguracion getPantallaConfiguracion() {
        return panelConfiguracion;
    }
}
