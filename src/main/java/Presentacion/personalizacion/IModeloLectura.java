package Presentacion.personalizacion;

/** Lo unico que la vista ve del modelo: leer la instantanea y suscribirse (ISP). */
public interface IModeloLectura {

    DatosVistaPersonalizacion obtenerDatosVista();

    void agregarObservador(IObservadorPersonalizacion observador);

    void quitarObservador(IObservadorPersonalizacion observador);
}
