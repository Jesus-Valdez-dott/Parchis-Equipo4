package Presentacion;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Colores con los que el jugador local quiere ver el tablero: el suyo y los
 * de sus tres contrincantes (los que eligio en Personalizar Jugador).
 *
 * Es un valor inmutable y puramente visual: no cambia el ColorJugador del
 * Dominio ni la logica de turnos. Solo traduce "asiento oficial" (ROJO, AZUL,
 * VERDE, AMARILLO, el nombre que viaja en el estado de la partida) a "color
 * con el que lo pinto yo".
 *
 * Regla de asignacion: mi asiento usa mi color; los otros tres asientos, en el
 * orden fijo ROJO, AZUL, VERDE, AMARILLO (el mismo en que el Host va sentando a
 * los jugadores), usan los rivales 1, 2 y 3.
 *
 * Si el jugador no ha personalizado nada, se usa CLASICO y el tablero se pinta
 * con los cuatro colores de siempre.
 */
public final class EsquemaColores {

    /** Asientos oficiales en el orden en que el Host los asigna. */
    static final List<String> ASIENTOS = List.of("ROJO", "AZUL", "VERDE", "AMARILLO");

    /** Sin personalizar: el tablero conserva sus cuatro colores clasicos. */
    public static final EsquemaColores CLASICO = new EsquemaColores(null, Collections.<Color>emptyList());

    private final Color propio;
    private final List<Color> rivales;

    private EsquemaColores(Color propio, List<Color> rivales) {
        this.propio = propio;
        this.rivales = rivales;
    }

    /**
     * Esquema con mi color y el de los tres rivales. Si algo falta o no son
     * exactamente tres rivales, devuelve CLASICO (nunca un esquema a medias).
     */
    public static EsquemaColores de(Color propio, List<Color> rivales) {
        if (propio == null || rivales == null || rivales.size() != 3) {
            return CLASICO;
        }
        for (Color c : rivales) {
            if (c == null) {
                return CLASICO;
            }
        }
        return new EsquemaColores(propio, Collections.unmodifiableList(new ArrayList<>(rivales)));
    }

    /**
     * Construye el esquema a partir de los ids que guarda el perfil y del
     * catalogo id -> RGB (0xRRGGBB). Sin perfil o con un id desconocido,
     * devuelve CLASICO.
     */
    public static EsquemaColores desde(String idPropio, List<String> idsRivales, Map<String, Integer> rgbPorId) {
        if (idPropio == null || idsRivales == null || rgbPorId == null) {
            return CLASICO;
        }
        Integer rgbPropio = rgbPorId.get(idPropio);
        if (rgbPropio == null) {
            return CLASICO;
        }
        List<Color> colores = new ArrayList<>();
        for (String id : idsRivales) {
            Integer rgb = id != null ? rgbPorId.get(id) : null;
            if (rgb == null) {
                return CLASICO;
            }
            colores.add(new Color(rgb));
        }
        return de(new Color(rgbPropio), colores);
    }

    public boolean esClasico() {
        return propio == null;
    }

    /**
     * Color con el que se pinta cada asiento oficial, visto desde mi asiento.
     * Mapa vacio = "usa los colores clasicos" (esquema clasico o asiento
     * desconocido, por ejemplo mientras no llega el primer estado del Host).
     */
    public Map<String, Color> paraAsiento(String miAsiento) {
        if (esClasico() || miAsiento == null || !ASIENTOS.contains(miAsiento)) {
            return Collections.emptyMap();
        }
        Map<String, Color> resultado = new LinkedHashMap<>();
        resultado.put(miAsiento, propio);
        int siguiente = 0;
        for (String asiento : ASIENTOS) {
            if (!asiento.equals(miAsiento)) {
                resultado.put(asiento, rivales.get(siguiente++));
            }
        }
        return Collections.unmodifiableMap(resultado);
    }
}
