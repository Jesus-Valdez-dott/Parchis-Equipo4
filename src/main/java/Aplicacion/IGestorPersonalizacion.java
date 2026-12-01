package Aplicacion;

import Aplicacion.dto.ConfiguracionPersonalizacionDTO;
import Aplicacion.dto.PerfilDTO;
import Aplicacion.dto.ResultadoPersonalizacionDTO;

/**
 * Contrato que Presentacion (ControladorPersonalizacion) usa para el caso de
 * uso Personalizar Jugador. Solo expone lo que la pantalla necesita.
 */
public interface IGestorPersonalizacion {

    /** Perfil a editar (el guardado o uno inicial) mas los catalogos de avatares y colores. */
    ConfiguracionPersonalizacionDTO cargarPersonalizacion();

    /** Valida y guarda el perfil. Los errores de validacion vuelven en el resultado, no como excepcion. */
    ResultadoPersonalizacionDTO guardarPerfil(PerfilDTO perfil);
}
