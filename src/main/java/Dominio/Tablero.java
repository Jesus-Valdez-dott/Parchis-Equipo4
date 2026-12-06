package Dominio;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tablero con 68 casillas numeradas y un pasillo de 7 casillas por color
 * que lleva a la meta.
 * Compone a las fichas, por eso sus operaciones reciben el idFicha.
 *
 * @author Jesús
 */
public class Tablero {

    /** Casillas seguras del perímetro con la configuración por defecto (dado 5, 3 por ala). */
    public static final Set<Integer> SEGURAS_POR_DEFECTO =
            Set.of(5, 12, 17, 22, 29, 34, 39, 46, 51, 56, 63, 68);
    private static final int CASILLAS_POR_ALA = 17;
    public static final int MAX_SEGURAS_POR_ALA = 5;
    /** Número de dado del reglamento original: con él la salida queda en la casilla 5 del ala. */
    public static final int NUMERO_SALIDA_POR_DEFECTO = 5;
    /**
     * Posiciones dentro del ala (1..17) que se vuelven seguras después de la salida,
     * en orden de preferencia. Se salta la que coincida con la salida.
     */
    private static final int[] CANDIDATAS_SEGURAS_ALA = {12, 17, 1, 8, 5, 15, 10, 3};
    /** Primera casilla de cada ala menos 1: amarillo 1..17, azul 18..34, rojo 35..51, verde 52..68. */
    private static final Map<ColorJugador, Integer> INICIO_ALA = Map.of(
            ColorJugador.AMARILLO, 0, ColorJugador.AZUL, 17,
            ColorJugador.ROJO, 34, ColorJugador.VERDE, 51);

    private final List<Casilla> casillas;
    private final Map<String, Ficha> fichas;
    private final int numCasillasSegurasPorAla;
    private int numeroSalida;
    private Map<ColorJugador, Integer> casillasDeSalida;

    public Tablero() {
        this(3);
    }

    public Tablero(int numCasillasSegurasPorAla) {
        this(numCasillasSegurasPorAla, NUMERO_SALIDA_POR_DEFECTO);
    }

    /**
     * @param numeroSalida número del dado para sacar ficha (1..6). La ficha sale a la
     *        casilla con ese número dentro del ala de su color (amarillo: casilla N,
     *        azul: 17 + N, rojo: 34 + N, verde: 51 + N), y esa casilla es segura.
     */
    public Tablero(int numCasillasSegurasPorAla, int numeroSalida) {
        if (numCasillasSegurasPorAla < 1 || numCasillasSegurasPorAla > MAX_SEGURAS_POR_ALA) {
            throw new IllegalArgumentException("Las casillas seguras por ala deben estar entre 1 y 5");
        }
        this.numCasillasSegurasPorAla = numCasillasSegurasPorAla;
        this.casillas = new ArrayList<>();
        this.fichas = new LinkedHashMap<>();
        for (int numero = 1; numero <= Ficha.CASILLAS_TABLERO; numero++) {
            casillas.add(new Casilla(numero, false));
        }
        configurarNumeroSalida(numeroSalida);
    }

    /**
     * Mueve las casillas de salida al número del dado configurado y recalcula
     * las casillas seguras (la salida siempre es la primera segura de cada ala).
     * Las entradas a los pasillos (68, 17, 34 y 51) no cambian.
     */
    public final void configurarNumeroSalida(int numeroSalida) {
        if (numeroSalida < 1 || numeroSalida > 6) {
            throw new IllegalArgumentException("El número de salida debe estar entre 1 y 6");
        }
        for (Casilla c : casillas) {
            if (!c.getFichasOcupantes().isEmpty()) {
                throw new IllegalStateException("No se puede cambiar la salida con fichas en el tablero");
            }
        }
        this.numeroSalida = numeroSalida;
        this.casillasDeSalida = new EnumMap<>(ColorJugador.class);
        for (Map.Entry<ColorJugador, Integer> ala : INICIO_ALA.entrySet()) {
            casillasDeSalida.put(ala.getKey(), ala.getValue() + numeroSalida);
        }
        Set<Integer> seguras = calcularIndicesSeguros(numCasillasSegurasPorAla, numeroSalida);
        for (Casilla c : casillas) {
            c.setSegura(seguras.contains(c.getId()));
        }
    }

    static Set<Integer> calcularIndicesSeguros(int cantidadPorAla, int numeroSalida) {
        List<Integer> posicionesAla = new ArrayList<>();
        posicionesAla.add(numeroSalida);
        for (int candidata : CANDIDATAS_SEGURAS_ALA) {
            if (posicionesAla.size() >= cantidadPorAla) {
                break;
            }
            if (!posicionesAla.contains(candidata)) {
                posicionesAla.add(candidata);
            }
        }
        java.util.TreeSet<Integer> seguras = new java.util.TreeSet<>();
        for (int ala = 0; ala < 4; ala++) {
            int base = ala * CASILLAS_POR_ALA;
            for (int posicion : posicionesAla) {
                seguras.add(base + posicion);
            }
        }
        return seguras;
    }

    /**
     * Distancia recorrida con la que una ficha aparece en su salida. Las distancias
     * se miden desde la casilla 5 del ala (salida del reglamento original), así la
     * entrada al pasillo sigue en la distancia 63 y la meta en la 71 con cualquier dado.
     */
    public int getDistanciaSalida() {
        return numeroSalida - NUMERO_SALIDA_POR_DEFECTO;
    }

    public int getNumeroSalida() {
        return numeroSalida;
    }

    /** Casillas seguras del perímetro, de menor a mayor. */
    public List<Integer> obtenerCasillasSeguras() {
        List<Integer> seguras = new ArrayList<>();
        for (Casilla c : casillas) {
            if (c.isSegura()) {
                seguras.add(c.getId());
            }
        }
        return seguras;
    }

    public Map<ColorJugador, Integer> obtenerCasillasDeSalida() {
        return new EnumMap<>(casillasDeSalida);
    }

    // ------------------------------------------------------------------
    // Registro de fichas y conversiones
    // ------------------------------------------------------------------

    public void registrarFichas(List<Ficha> fichasJugador) {
        for (Ficha f : fichasJugador) {
            fichas.put(f.getIdFicha(), f);
        }
    }

    public void retirarFichas(List<Ficha> fichasJugador) {
        for (Ficha ficha : fichasJugador) {
            fichas.remove(ficha.getIdFicha());
        }
    }

    public Ficha obtenerFicha(String idFicha) {
        return fichas.get(idFicha);
    }

    public int obtenerCasillaSalida(ColorJugador color) {
        return casillasDeSalida.getOrDefault(color, 0);
    }

    /**
     * Convierte la distancia recorrida de una ficha en su posición:
     * 1..68 número de casilla, 69..75 casilla de su pasillo, 76 meta.
     * Ej. amarillo: distancia 0 -> casilla 5, distancia 63 -> casilla 68.
     * Con dado de salida 3 la ficha aparece en la distancia -2 (casilla 3).
     */
    public int calcularCasilla(ColorJugador color, int distancia) {
        if (distancia >= Ficha.DISTANCIA_TOTAL_META) {
            return Ficha.POSICION_META;
        }
        if (distancia > Ficha.DISTANCIA_ENTRADA_PASILLO) {
            return Ficha.CASILLAS_TABLERO + (distancia - Ficha.DISTANCIA_ENTRADA_PASILLO);
        }
        int referencia = obtenerCasillaSalida(color) - getDistanciaSalida();
        return Math.floorMod(referencia - 1 + distancia, Ficha.CASILLAS_TABLERO) + 1;
    }

    public boolean esCasillaSegura(int idCasilla) {
        return enPerimetro(idCasilla) && casilla(idCasilla).isSegura();
    }

    public List<Ficha> obtenerFichasEnCasilla(int idCasilla) {
        if (enPerimetro(idCasilla)) {
            return casilla(idCasilla).getFichasOcupantes();
        }
        return new ArrayList<>();
    }

    // ------------------------------------------------------------------
    // Operaciones del tablero
    // ------------------------------------------------------------------

    /**
     * Rechaza recorridos que cruzan una barrera, terminan en una casilla llena
     * o rebotan fuera del pasillo final.
     */
    public boolean validarMovimiento(String idFicha, int pasos) {
        Ficha ficha = fichas.get(idFicha);
        if (ficha == null || "EN_META".equals(ficha.getEstado())) {
            return false;
        }
        if ("EN_BASE".equals(ficha.getEstado())) {
            // Con la salida llena solo puede salir si se come a un rival que está ahí.
            return !casilla(obtenerCasillaSalida(ficha.getColor())).estaLlena()
                    || obtenerFichaCapturableEnSalida(idFicha) != null;
        }

        int inicio = ficha.getDistanciaRecorrida();
        int fin = Math.min(inicio + pasos, Ficha.DISTANCIA_TOTAL_META);
        for (int d = inicio + 1; d <= fin && d <= Ficha.DISTANCIA_ENTRADA_PASILLO; d++) {
            if (casilla(calcularCasilla(ficha.getColor(), d)).esBarrera()) {
                return false;
            }
        }

        int destino = calcularDistanciaDestino(inicio, pasos);
        if (destino <= Ficha.DISTANCIA_ENTRADA_PASILLO && inicio + pasos > Ficha.DISTANCIA_TOTAL_META) {
            return false; // el rebote no puede sacarla del pasillo
        }
        int casillaDestino = calcularCasilla(ficha.getColor(), destino);
        if (enPerimetro(casillaDestino)) {
            Casilla c = casilla(casillaDestino);
            // Se permite caer donde hay una sola ficha rival (captura o casilla segura compartida)
            return !c.estaLlena();
        }
        return true;
    }

    /** destino = nueva distancia recorrida (ya con rebote aplicado). */
    public void moverFicha(String idFicha, int destino) {
        Ficha ficha = fichas.get(idFicha);
        quitarDeCasilla(ficha);
        int casilla = calcularCasilla(ficha.getColor(), destino);
        ficha.setDistanciaRecorrida(destino);
        ficha.actualizarPosicion(casilla);
        if (enPerimetro(casilla)) {
            casilla(casilla).agregarFicha(ficha);
        }
    }

    /**
     * Si la ficha está en base y su salida está llena con al menos una ficha rival,
     * devuelve la rival que llegó al final: esa es la que se come al salir.
     * La captura en la salida aplica aunque sea casilla segura.
     */
    public String obtenerFichaCapturableEnSalida(String idFicha) {
        Ficha ficha = fichas.get(idFicha);
        if (ficha == null || !"EN_BASE".equals(ficha.getEstado())) {
            return null;
        }
        Casilla salida = casilla(obtenerCasillaSalida(ficha.getColor()));
        if (!salida.estaLlena()) {
            return null;
        }
        List<Ficha> ocupantes = salida.getFichasOcupantes();
        for (int i = ocupantes.size() - 1; i >= 0; i--) {
            if (ocupantes.get(i).getColor() != ficha.getColor()) {
                return ocupantes.get(i).getIdFicha();
            }
        }
        return null;
    }

    public void sacarFicha(String idFicha) {
        Ficha ficha = fichas.get(idFicha);
        int salida = obtenerCasillaSalida(ficha.getColor());
        ficha.activar(salida, getDistanciaSalida());
        casilla(salida).agregarFicha(ficha);
    }

    public void capturarFicha(String idFicha) {
        Ficha victima = fichas.get(idFicha);
        quitarDeCasilla(victima);
        victima.regresarABase();
    }

    public void llevarAMeta(String idFicha) {
        Ficha ficha = fichas.get(idFicha);
        quitarDeCasilla(ficha);
        ficha.llegarAMeta();
    }

    /** Devuelve la ficha a la base, salvo que ya haya llegado a la meta. */
    public void regresarUltimaFicha(String idFicha) {
        Ficha ficha = fichas.get(idFicha);
        if (ficha == null || "EN_META".equals(ficha.getEstado())) {
            return;
        }
        quitarDeCasilla(ficha);
        ficha.regresarABase();
    }

    public List<String> obtenerFichasEnBarrera(String idJugador) {
        List<String> enBarrera = new ArrayList<>();
        String prefijo = idJugador + "_F";
        for (Casilla c : casillas) {
            if (c.esBarrera()) {
                for (Ficha f : c.getFichasOcupantes()) {
                    if (f.getIdFicha().startsWith(prefijo)) {
                        enBarrera.add(f.getIdFicha());
                    }
                }
            }
        }
        return enBarrera;
    }

    public void configurarSalidas(Map<ColorJugador, Integer> configuracion) {
        this.casillasDeSalida = new EnumMap<>(configuracion);
    }

    public int getNumCasillasSegurasPorAla() {
        return numCasillasSegurasPorAla;
    }

    // ------------------------------------------------------------------
    // Auxiliares
    // ------------------------------------------------------------------

    /** Calcula la distancia final; los pasos que exceden la meta se recorren hacia atrás. */
    static int calcularDistanciaDestino(int distanciaActual, int pasos) {
        int nueva = distanciaActual + pasos;
        if (nueva > Ficha.DISTANCIA_TOTAL_META) {
            nueva = Ficha.DISTANCIA_TOTAL_META - (nueva - Ficha.DISTANCIA_TOTAL_META);
        }
        return nueva;
    }

    private void quitarDeCasilla(Ficha ficha) {
        if (enPerimetro(ficha.getPosicion())) {
            casilla(ficha.getPosicion()).quitarFicha(ficha);
        }
    }

    private boolean enPerimetro(int numeroCasilla) {
        return numeroCasilla >= 1 && numeroCasilla <= Ficha.CASILLAS_TABLERO;
    }

    private Casilla casilla(int numeroCasilla) {
        return casillas.get(numeroCasilla - 1);
    }
}
