package Aplicacion.dto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Todo lo que necesita la pantalla al abrir Personalizar Jugador: el perfil a
 * editar y los catalogos de avatares y colores. Inmutable.
 */
public final class ConfiguracionPersonalizacionDTO {

    private final PerfilDTO perfil;
    private final List<AvatarDTO> avatares;
    private final List<ColorDTO> colores;

    public ConfiguracionPersonalizacionDTO(PerfilDTO perfil, List<AvatarDTO> avatares,
            List<ColorDTO> colores) {
        this.perfil = perfil;
        this.avatares = Collections.unmodifiableList(
                avatares == null ? new ArrayList<AvatarDTO>() : new ArrayList<>(avatares));
        this.colores = Collections.unmodifiableList(
                colores == null ? new ArrayList<ColorDTO>() : new ArrayList<>(colores));
    }

    public PerfilDTO getPerfil() {
        return perfil;
    }

    public List<AvatarDTO> getAvatares() {
        return avatares;
    }

    public List<ColorDTO> getColores() {
        return colores;
    }
}
