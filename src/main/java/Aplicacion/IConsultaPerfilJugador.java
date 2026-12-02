package Aplicacion;

import Aplicacion.dto.PerfilDTO;
import java.util.Optional;

/**
 * Consulta de solo lectura del perfil guardado. Es la puerta de entrada para el
 * flujo de inicio / lobby (crear o unirse a una sala): se mantiene separada de
 * IGestorPersonalizacion para que cada cliente dependa solo de lo que usa.
 */
public interface IConsultaPerfilJugador {

    /** Perfil guardado en esta sesion; vacio si el jugador aun no personaliza. */
    Optional<PerfilDTO> obtenerPerfilGuardado();
}
