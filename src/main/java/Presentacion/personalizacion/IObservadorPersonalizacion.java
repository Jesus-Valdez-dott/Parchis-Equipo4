package Presentacion.personalizacion;

/** Observer del modelo: se avisa que algo cambio, sin enviar datos (la vista los lee, modelo Pull). */
public interface IObservadorPersonalizacion {

    void actualizar();
}
