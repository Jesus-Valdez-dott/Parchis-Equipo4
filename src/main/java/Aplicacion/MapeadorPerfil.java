package Aplicacion;

import Aplicacion.dto.AvatarDTO;
import Aplicacion.dto.ColorDTO;
import Aplicacion.dto.PerfilDTO;
import Aplicacion.dto.ResultadoPersonalizacionDTO;
import Dominio.perfil.Avatar;
import Dominio.perfil.ColorFicha;
import Dominio.perfil.PerfilJugador;
import Dominio.perfil.ResultadoValidacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Traduce entre las entidades de Dominio.perfil y los DTO de Aplicacion.dto.
 * Es el unico lugar de Aplicacion que conoce ambos lados (SRP): asi
 * Presentacion nunca importa Dominio.
 */
public class MapeadorPerfil {

    public PerfilDTO aPerfilDTO(PerfilJugador perfil) {
        Objects.requireNonNull(perfil, "perfil");
        List<String> idsRivales = new ArrayList<>();
        for (ColorFicha color : perfil.getColoresRivales()) {
            idsRivales.add(color == null ? null : color.getIdentificador());
        }
        Avatar avatar = perfil.getAvatarElegido();
        ColorFicha propio = perfil.getColorPropio();
        return new PerfilDTO(perfil.getNombre(),
                avatar == null ? null : avatar.getIdentificador(),
                propio == null ? null : propio.getIdentificador(),
                idsRivales);
    }

    public List<AvatarDTO> aAvatarDTOs(List<Avatar> avatares) {
        Objects.requireNonNull(avatares, "avatares");
        List<AvatarDTO> dtos = new ArrayList<>();
        for (Avatar a : avatares) {
            dtos.add(new AvatarDTO(a.getIdentificador(), a.getRutaImagen()));
        }
        return dtos;
    }

    public List<ColorDTO> aColorDTOs(List<ColorFicha> colores) {
        Objects.requireNonNull(colores, "colores");
        List<ColorDTO> dtos = new ArrayList<>();
        for (ColorFicha c : colores) {
            dtos.add(new ColorDTO(c.getIdentificador(), c.getNombre(), c.getValor()));
        }
        return dtos;
    }

    public ResultadoPersonalizacionDTO aResultadoDTO(ResultadoValidacion resultado) {
        Objects.requireNonNull(resultado, "resultado");
        return new ResultadoPersonalizacionDTO(resultado.esValido(), resultado.getErrores());
    }
}
