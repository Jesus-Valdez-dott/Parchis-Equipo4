package Presentacion.personalizacion;

import Aplicacion.IGestorPersonalizacion;
import Aplicacion.dto.PerfilDTO;
import Aplicacion.dto.ResultadoPersonalizacionDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * controller del MVC. Recibe los eventos de la vista, hace solo la
 * comprobacion basica de entrada (vacio o sin seleccionar) y delega en
 * Aplicacion. Las reglas de negocio las valida Dominio. Escribe en el modelo;
 * no conoce ninguna vista, ningun observador ni Swing.
 */
public class ControladorPersonalizacion implements IControladorPersonalizacion {

    private final ModeloPresentacionPersonalizacion modelo;
    private final IGestorPersonalizacion gestor;

    public ControladorPersonalizacion(ModeloPresentacionPersonalizacion modelo, IGestorPersonalizacion gestor) {
        this.modelo = Objects.requireNonNull(modelo, "modelo");
        this.gestor = Objects.requireNonNull(gestor, "gestor");
    }

    @Override
    public void iniciarPersonalizacion() {
        modelo.cargarConfiguracion(gestor.cargarPersonalizacion());
    }

    @Override
    public void seleccionarSeccion(SeccionPersonalizacion seccion) {
        modelo.establecerSeccion(seccion);
    }

    @Override
    public void cambiarNombre(String nombre) {
        modelo.establecerNombre(nombre);
    }

    @Override
    public void seleccionarAvatar(String idAvatar) {
        modelo.establecerAvatar(idAvatar);
    }

    @Override
    public void seleccionarColorPropio(String idColor) {
        modelo.establecerColorPropio(idColor);
    }

    @Override
    public void seleccionarColorRival(int posicion, String idColor) {
        modelo.establecerColorRival(posicion, idColor);
    }

    @Override
    public void seleccionarColor(String idColor) {
        modelo.asignarColorActivo(idColor);
    }

    @Override
    public void guardar() {
        if (modelo.obtenerDatosVista().getEstado() != EstadoPantalla.EDITANDO) {
            return;   // ya se guardo o cancelo: evita guardar dos veces
        }
        PerfilDTO borrador = modelo.obtenerBorrador();

        List<String> faltantes = validarEntradaBasica(borrador);
        if (!faltantes.isEmpty()) {
            modelo.establecerErrores(faltantes);
            return;
        }

        ResultadoPersonalizacionDTO resultado = gestor.guardarPerfil(borrador);
        if (resultado.isValido()) {
            modelo.marcarGuardado();
        } else {
            modelo.establecerErrores(resultado.getErrores());
        }
    }

    /** Cancelar se queda en Presentacion: el borrador vive en el modelo, no hay nada que avisar a Aplicacion. */
    @Override
    public void cancelar() {
        if (modelo.obtenerDatosVista().getEstado() == EstadoPantalla.EDITANDO) {
            modelo.marcarCancelado();
        }
    }

    /** Solo lo que se puede comprobar sin reglas de negocio: que no falte nada por llenar o elegir. */
    private List<String> validarEntradaBasica(PerfilDTO borrador) {
        List<String> errores = new ArrayList<>();
        if (borrador.getNombre() == null || borrador.getNombre().trim().isEmpty()) {
            errores.add("Debe escribir un nombre.");
        }
        if (borrador.getIdAvatar() == null) {
            errores.add("Debe seleccionar un avatar.");
        }
        if (borrador.getIdColorPropio() == null) {
            errores.add("Debe seleccionar el color de sus fichas.");
        }
        if (borrador.getIdsColoresRivales().contains(null)) {
            errores.add("Debe seleccionar un color para cada uno de sus "
                    + ModeloPresentacionPersonalizacion.CANTIDAD_RIVALES + " contrincantes.");
        }
        return errores;
    }
}
