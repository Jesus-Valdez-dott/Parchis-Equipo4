package Presentacion.personalizacion;

/** Eventos que la vista le envia al controlador. El controlador nunca llama de vuelta a la vista. */
public interface IControladorPersonalizacion {

    /** Carga el perfil a editar y los catalogos desde Aplicacion. */
    void iniciarPersonalizacion();

    void seleccionarSeccion(SeccionPersonalizacion seccion);

    void cambiarNombre(String nombre);

    void seleccionarAvatar(String idAvatar);

    void seleccionarColorPropio(String idColor);

    /** @param posicion 0 a 2 (contrincante 1 a 3) */
    void seleccionarColorRival(int posicion, String idColor);

    /** Asigna el color al jugador activo (tu y luego los contrincantes, en orden circular). */
    void seleccionarColor(String idColor);

    void guardar();

    void cancelar();
}
