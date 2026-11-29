package com.parchis.presentacion;

import com.parchis.aplicacion.ExcepcionRed;
import com.parchis.aplicacion.IController;
import com.parchis.dominio.ConfiguracionPartida;
import com.parchis.dominio.ExcepcionParametroInvalido;

/**
 * Controlador MVC para el caso de uso CU-01: Configurar Partida.
 */
public class ControladorConfiguracion {

    private final IController gestor;
    private final ModeloPresentacion modelo;

    public ControladorConfiguracion(IController gestor, ModeloPresentacion modelo) {
        this.gestor = gestor;
        this.modelo = modelo;
    }

    public void solicitarConfiguracion() {
        modelo.setMensajeError(null);
        modelo.setErrorRed(false);
        modelo.setPantallaActual(ModeloPresentacion.PANTALLA_CONFIGURACION);
        modelo.notificarObservadores();
    }

    public void confirmarConfiguracion(int fichas, int seguras, int dadoSalida, int puerto) {
        try {
            ConfiguracionPartida config = gestor.configurarNuevaPartida(fichas, seguras, dadoSalida, puerto);
            modelo.setMensajeError(null);
            modelo.setErrorRed(false);
            modelo.setConfiguracionActiva(config);
            modelo.setPuertoActivo(puerto);
            modelo.setPantallaActual(ModeloPresentacion.PANTALLA_LOBBY);
            modelo.notificarObservadores();
        } catch (ExcepcionParametroInvalido e) {
            modelo.setErrorRed(false);
            modelo.setMensajeError(e.getMessage());
            modelo.notificarObservadores();
        } catch (ExcepcionRed e) {
            modelo.setErrorRed(true);
            modelo.setMensajeError(e.getMessage());
            modelo.notificarObservadores();
        }
    }

    public void cancelarConfiguracion() {
        modelo.setMensajeError(null);
        modelo.setErrorRed(false);
        modelo.setPantallaActual(ModeloPresentacion.PANTALLA_INICIO);
        modelo.notificarObservadores();
    }

    public void salirDeLobby() {
        gestor.cerrarSalaHost();
        modelo.setConfiguracionActiva(null);
        modelo.setMensajeError(null);
        modelo.setErrorRed(false);
        modelo.setPantallaActual(ModeloPresentacion.PANTALLA_INICIO);
        modelo.notificarObservadores();
    }

    public void limpiarError() {
        modelo.setMensajeError(null);
        modelo.setErrorRed(false);
        modelo.notificarObservadores();
    }
}
