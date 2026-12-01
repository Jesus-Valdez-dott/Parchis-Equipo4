package Aplicacion;

import Aplicacion.dto.ConfiguracionPersonalizacionDTO;
import Aplicacion.dto.PerfilDTO;
import Aplicacion.dto.ResultadoPersonalizacionDTO;
import Dominio.IFachadaPartida;
import java.util.Objects;
import java.util.Optional;

/**
 * Servicio de aplicacion de Personalizar Jugador. Orquesta el caso de uso sin
 * reglas de negocio: no valida nada, delega en la fachada de Dominio y traduce
 * el resultado con MapeadorPerfil. Es 100% local: no usa Infraestructura.
 */
public class GestorPersonalizacion implements IGestorPersonalizacion, IConsultaPerfilJugador {

    private final IFachadaPartida fachada;
    private final MapeadorPerfil mapeador;

    public GestorPersonalizacion(IFachadaPartida fachada, MapeadorPerfil mapeador) {
        this.fachada = Objects.requireNonNull(fachada, "fachada");
        this.mapeador = Objects.requireNonNull(mapeador, "mapeador");
    }

    @Override
    public ConfiguracionPersonalizacionDTO cargarPersonalizacion() {
        return new ConfiguracionPersonalizacionDTO(
                mapeador.aPerfilDTO(fachada.obtenerPerfilParaEdicion()),
                mapeador.aAvatarDTOs(fachada.obtenerAvatares()),
                mapeador.aColorDTOs(fachada.obtenerColores()));
    }

    @Override
    public ResultadoPersonalizacionDTO guardarPerfil(PerfilDTO perfil) {
        Objects.requireNonNull(perfil, "perfil");
        return mapeador.aResultadoDTO(fachada.guardarPerfilJugador(
                perfil.getNombre(),
                perfil.getIdAvatar(),
                perfil.getIdColorPropio(),
                perfil.getIdsColoresRivales()));
    }

    @Override
    public Optional<PerfilDTO> obtenerPerfilGuardado() {
        return fachada.obtenerPerfilJugador().map(mapeador::aPerfilDTO);
    }
}
