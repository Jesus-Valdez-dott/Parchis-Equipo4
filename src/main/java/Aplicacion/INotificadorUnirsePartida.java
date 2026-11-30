package Aplicacion;

/**
 * Recibe del flujo de unión los cambios que debe reflejar la presentación.
 */
public interface INotificadorUnirsePartida {

    void actualizarConexion(boolean conectado);

    void actualizarResultado(String resultado);

    void mostrarError(String mensaje);
}
