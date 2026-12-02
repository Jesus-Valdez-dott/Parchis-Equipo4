package Presentacion;

import Aplicacion.ControlUnirsePartida;
import Aplicacion.INotificadorUnirsePartida;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import javax.swing.SwingUtilities;

/**
 * Adapta las acciones de la pantalla al modelo y al servicio de aplicación.
 */
public final class ControladorUnirsePartida implements INotificadorUnirsePartida {

    private final ModeloUnirsePartida modelo;
    private final PantallaUnirsePartida pantalla;
    private final Runnable alUnirse;
    private ControlUnirsePartida controlAplicacion;

    public ControladorUnirsePartida(ModeloUnirsePartida modelo, PantallaUnirsePartida pantalla,
            Runnable alUnirse) {
        this.modelo = modelo;
        this.pantalla = pantalla;
        this.alUnirse = alUnirse;
    }

    public void setControlAplicacion(ControlUnirsePartida controlAplicacion) {
        this.controlAplicacion = controlAplicacion;
    }

    public void unirsePartida(String ip, int puerto) {
        if (controlAplicacion == null) {
            throw new IllegalStateException("No se configuró el servicio de unión");
        }
        modelo.guardarDatosConexion(ip, puerto);
        pantalla.getBotonConectarPorIp().setEnabled(false);
        pantalla.getBotonAtras().setEnabled(false);
        pantalla.mostrarConectando();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controlAplicacion.unirsePartida(modelo.getIp(), modelo.getPuerto());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    actualizarConexion(false);
                    mostrarError("Se interrumpió el intento de conexión.");
                } catch (ExecutionException e) {
                    actualizarConexion(false);
                    Throwable causa = e.getCause();
                    mostrarError("No se pudo conectar con el Host: "
                            + (causa == null ? e.getMessage() : causa.getMessage()));
                }
            }
        }.execute();
    }

    @Override
    public void actualizarConexion(boolean conectado) {
        modelo.actualizarConexion(conectado);
        pantalla.actualizarEstadoConexion(conectado);
        if (!conectado) {
            SwingUtilities.invokeLater(() -> {
                pantalla.getBotonConectarPorIp().setEnabled(true);
                pantalla.getBotonAtras().setEnabled(true);
            });
        }
    }

    @Override
    public void actualizarResultado(String resultado) {
        modelo.actualizarResultado(resultado);
        SwingUtilities.invokeLater(() -> {
            pantalla.mostrarResultado(modelo.obtenerResultado());
            alUnirse.run();
        });
    }

    @Override
    public void mostrarError(String mensaje) {
        modelo.actualizarResultado(mensaje);
        if (mensaje != null && mensaje.startsWith("Ese avatar ya está ocupado")) {
            pantalla.mostrarSelectorAvatarOcupado(
                    modelo.getIdAvatarJugador(), this::cambiarAvatarYReintentar);
        } else {
            pantalla.mostrarError(modelo.obtenerResultado());
        }
    }

    private void cambiarAvatarYReintentar(String idAvatar) {
        if (idAvatar.equals(modelo.getIdAvatarJugador())) {
            pantalla.mostrarError("Selecciona un avatar diferente al que ya está ocupado.");
            return;
        }
        modelo.seleccionarAvatarJugador(idAvatar);
        controlAplicacion.seleccionarAvatar(idAvatar);
        unirsePartida(modelo.getIp(), modelo.getPuerto());
    }
}
