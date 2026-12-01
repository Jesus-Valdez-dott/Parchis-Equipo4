package Dominio.perfil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Catalogo fijo de avatares disponibles (12 segun el Storyboard).
 * Las imagenes se resuelven como recursos del classpath:
 * /avatares/avatar1.png ... /avatares/avatar12.png (mismo nombre que usa la pantalla)
 */
public class CatalogoAvatares {

    public static final int CANTIDAD_POR_DEFECTO = 12;

    private final List<Avatar> avatares;

    public CatalogoAvatares() {
        List<Avatar> lista = new ArrayList<>();
        for (int i = 1; i <= CANTIDAD_POR_DEFECTO; i++) {
            String id = "avatar" + i;
            lista.add(new Avatar(id, "/avatares/" + id + ".png"));
        }
        this.avatares = Collections.unmodifiableList(lista);
    }

    public List<Avatar> obtenerTodos() {
        return avatares;
    }

    public Avatar obtenerPrimero() {
        return avatares.get(0);
    }

    public Optional<Avatar> buscarPorId(String identificador) {
        if (identificador == null) {
            return Optional.empty();
        }
        for (Avatar avatar : avatares) {
            if (avatar.getIdentificador().equals(identificador)) {
                return Optional.of(avatar);
            }
        }
        return Optional.empty();
    }
}

