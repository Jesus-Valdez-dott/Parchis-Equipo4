package com.parchis.presentacion;

import com.parchis.dominio.ConfiguracionPartida;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de Presentación observable para el flujo de CU-01.
 */
public class ModeloPresentacion implements IModeloLectura {

    public static final String PANTALLA_INICIO = "INICIO";
    public static final String PANTALLA_CONFIGURACION = "CONFIGURACION";
    public static final String PANTALLA_LOBBY = "LOBBY";

    private String pantallaActual = PANTALLA_INICIO;
    private String mensajeError;
    private boolean errorRed;
    private ConfiguracionPartida configuracionActiva;
    private int puertoActivo = 5000;
    private final List<IObservadorPartida> observadores = new ArrayList<>();

    @Override
    public String getPantallaActual() {
        return pantallaActual;
    }

    public void setPantallaActual(String pantalla) {
        this.pantallaActual = pantalla;
    }

    @Override
    public String getMensajeError() {
        return mensajeError;
    }

    public void setMensajeError(String motivo) {
        this.mensajeError = motivo;
    }

    @Override
    public boolean isErrorRed() {
        return errorRed;
    }

    public void setErrorRed(boolean errorRed) {
        this.errorRed = errorRed;
    }

    @Override
    public ConfiguracionPartida getConfiguracionActiva() {
        return configuracionActiva;
    }

    public void setConfiguracionActiva(ConfiguracionPartida config) {
        this.configuracionActiva = config;
    }

    @Override
    public int getPuertoActivo() {
        return puertoActivo;
    }

    public void setPuertoActivo(int puerto) {
        this.puertoActivo = puerto;
    }

    public void agregarObservador(IObservadorPartida obs) {
        if (obs != null && !observadores.contains(obs)) {
            observadores.add(obs);
        }
    }

    public void notificarObservadores() {
        for (IObservadorPartida obs : new ArrayList<>(observadores)) {
            obs.actualizar();
        }
    }
}
