package com.parchis.aplicacion;

import com.parchis.dominio.ConfiguracionPartida;
import com.parchis.dominio.IFachadaPartida;
import com.parchis.infraestructura.IGestorRed;
import com.parchis.infraestructura.INotificadorRed;

/**
 * Orquestador de la capa de Aplicación para CU-01: Configurar Partida.
 */
public class GestorJuego implements IController, INotificadorRed {

    private final IFachadaPartida fachada;
    private final IGestorRed gestorRed;
    private String ultimoErrorRed;

    public GestorJuego(IFachadaPartida fachada, IGestorRed gestorRed) {
        this.fachada = fachada;
        this.gestorRed = gestorRed;
    }

    @Override
    public ConfiguracionPartida configurarNuevaPartida(int fichas, int seguras, int dadoSalida, int puerto) {
        this.ultimoErrorRed = null;
        ConfiguracionPartida config = fachada.crearPartidaConfigurada(fichas, seguras, dadoSalida);
        boolean ok = gestorRed.iniciarServidorHost(puerto);
        if (!ok) {
            String motivo = (ultimoErrorRed != null && !ultimoErrorRed.isBlank())
                    ? ultimoErrorRed
                    : "No se pudo abrir el puerto TCP " + puerto
                            + " (puerto en uso). La creación de la partida fue revertida.";
            throw new ExcepcionRed(motivo);
        }
        return config;
    }

    @Override
    public void cerrarSalaHost() {
        gestorRed.detenerServidorHost();
        fachada.revertirCreacionPartida();
    }

    @Override
    public void onErrorRed(String motivo) {
        this.ultimoErrorRed = motivo;
        fachada.revertirCreacionPartida();
    }
}
