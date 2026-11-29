package com.parchis.main;

import com.parchis.aplicacion.GestorJuego;
import com.parchis.aplicacion.IController;
import com.parchis.dominio.FachadaPartida;
import com.parchis.dominio.IFachadaPartida;
import com.parchis.infraestructura.GestorRed;
import com.parchis.presentacion.ControladorConfiguracion;
import com.parchis.presentacion.ModeloPresentacion;
import com.parchis.presentacion.VentanaPrincipal;
import javax.swing.SwingUtilities;

/**
 * Ensamblador principal del caso de uso CU-01: Configurar Partida.
 */
public class Parchis {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            IFachadaPartida fachada = new FachadaPartida();
            GestorRed gestorRed = new GestorRed();
            GestorJuego gestorJuego = new GestorJuego(fachada, gestorRed);
            gestorRed.setNotificador(gestorJuego);

            IController controller = gestorJuego;
            ModeloPresentacion modelo = new ModeloPresentacion();
            ControladorConfiguracion controlador = new ControladorConfiguracion(controller, modelo);

            VentanaPrincipal ventana = new VentanaPrincipal(modelo, controlador);
            modelo.agregarObservador(ventana);
            modelo.agregarObservador(ventana.getPantallaConfiguracion());

            ventana.setVisible(true);
        });
    }
}
