package Presentacion.personalizacion;

/**
 * Resultado de la personalizacion. El controlador no puede ordenar a la vista
 * que se cierre; lo registra aqui y la vista reacciona al observar el modelo.
 */
public enum EstadoPantalla {
    EDITANDO,
    GUARDADO,
    CANCELADO
}
