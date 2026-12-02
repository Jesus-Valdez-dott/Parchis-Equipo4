package Aplicacion.dto;

import java.util.Objects;

/** Avatar disponible, listo para mostrarse en la vista. Inmutable. */
public final class AvatarDTO {

    private final String id;
    private final String rutaImagen;

    public AvatarDTO(String id, String rutaImagen) {
        this.id = id;
        this.rutaImagen = rutaImagen;
    }

    public String getId() {
        return id;
    }

    public String getRutaImagen() {
        return rutaImagen;
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof AvatarDTO)) {
            return false;
        }
        AvatarDTO a = (AvatarDTO) otro;
        return Objects.equals(id, a.id) && Objects.equals(rutaImagen, a.rutaImagen);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rutaImagen);
    }
}
