package Presentacion;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.RadialGradientPaint;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Dibuja las 68 casillas del perímetro, las cuatro salidas y los pasillos de
 * llegada, junto con las fichas y sus colores.
 *
 * Geometría: el tablero mide 21 unidades (u). Cada brazo de la cruz mide 7u de
 * ancho (3 columnas) y 8 filas de 1u (la fila más interna es un trapecio). El
 * brazo de arriba se define una sola vez y los otros tres se obtienen rotándolo.
 *
 * Solo pinta lo que recibe; no conoce al modelo.
 *
 * @author Jesús
 */
public class PanelTablero extends JPanel {

    private static final long serialVersionUID = 1L;

    // Colores de los cuatro brazos del tablero.
    static final Color ROJO = new Color(0xD3, 0x2F, 0x2F);
    static final Color AZUL = new Color(0x2C, 0x6E, 0xC6);
    static final Color VERDE = new Color(0x23, 0x92, 0x4B);
    static final Color AMARILLO = new Color(0xF2, 0xC7, 0x26);
    /** Se ocultan durante el juego; activarlos ayuda a depurar posiciones. */
    private static final boolean MOSTRAR_NUMEROS = false;
    private static final Color CREMA = new Color(0xF5, 0xE9, 0xD0);

    private static final int UNIDADES = 21;
    /** Brazos en orden de rotación: 0 arriba, 1 derecha, 2 abajo, 3 izquierda. */
    private static final String[] COLOR_BRAZO = {"ROJO", "AZUL", "AMARILLO", "VERDE"};
    /** Casilla central exterior de cada brazo (casilla de entrada al pasillo). */
    private static final int[] CASILLA_ENTRADA = {34, 17, 68, 51};
    private static final int[] POSICIONES_SEGURAS_ALA = {5, 12, 17, 1, 8};
    private static final Map<Integer, String> SALIDAS_POR_DEFECTO =
            Map.of(39, "ROJO", 22, "AZUL", 5, "AMARILLO", 56, "VERDE");
    private static final Color DORADO = new Color(0xE0, 0xA8, 0x2E);
    private static final Color DORADO_CLARO = new Color(0xFF, 0xF3, 0xC9);
    private static final Color TINTA = new Color(0x42, 0x2F, 0x33);

    // Datos a pintar (los pone la PantallaPartida)
    private Map<String, Integer> posiciones = new LinkedHashMap<>();
    private Map<String, Integer> posicionesAnimacionDesde;
    private Map<String, String> coloresJugadores = new HashMap<>();
    private List<String> fichasSeleccionables = new ArrayList<>();
    
    /** Color con el que se pinta cada asiento (ROJO, AZUL...); vacio = colores clasicos. */
    private Map<String, Color> paleta = new HashMap<>();
    
    private int casillasSegurasPorAla = 3;
    /** Número del dado para salir; se pinta en la casilla de salida de cada color. */
    private int numeroSalida = 5;
    /** Casillas seguras que manda el Dominio (vacío = cálculo por defecto). */
    private java.util.Set<Integer> casillasSeguras = java.util.Collections.emptySet();
    /** Casilla de salida -> color. */
    private Map<Integer, String> salidas = SALIDAS_POR_DEFECTO;
    private long inicioAnimacion;
    private Timer temporizadorAnimacion;
    /** Repinta el halo de las fichas que se pueden mover. */
    private Timer temporizadorPulso;

    // Dónde quedó dibujada cada ficha (para detectar clics)
    private final Map<String, Ellipse2D> fichasDibujadas = new HashMap<>();
    private Consumer<String> alSeleccionarFicha = id -> { };

    public PanelTablero() {
        setOpaque(false);
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String id = fichaMovibleEn(e.getPoint());
                if (id != null) {
                    alSeleccionarFicha.accept(id);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(fichaMovibleEn(e.getPoint()) != null
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    /** Ficha que se puede mover bajo el punto (el halo también cuenta), o null. */
    private String fichaMovibleEn(Point2D punto) {
        for (Map.Entry<String, Ellipse2D> f : fichasDibujadas.entrySet()) {
            if (!fichasSeleccionables.contains(f.getKey())) {
                continue;
            }
            Ellipse2D c = f.getValue();
            double radio = c.getWidth() / 2 * 1.25;
            if (punto.distance(c.getCenterX(), c.getCenterY()) <= radio) {
                return f.getKey();
            }
        }
        return null;
    }

    public void setAlSeleccionarFicha(Consumer<String> accion) {
        this.alSeleccionarFicha = accion;
    }

    public void mostrar(Map<String, Integer> posiciones, Map<String, String> coloresJugadores,
            List<String> fichasSeleccionables, int casillasSegurasPorAla) {
        mostrar(posiciones, coloresJugadores, fichasSeleccionables, casillasSegurasPorAla, 5, null, null);
    }

    /**
     * @param numeroSalida      número del dado para sacar ficha (se dibuja en cada salida)
     * @param casillasSeguras   casillas seguras calculadas por el Dominio
     * @param casillasSalida    color -> casilla de salida (cambia con el número de salida)
     */
    public void mostrar(Map<String, Integer> posiciones, Map<String, String> coloresJugadores,
            List<String> fichasSeleccionables, int casillasSegurasPorAla, int numeroSalida,
            List<Integer> casillasSeguras, Map<String, Integer> casillasSalida) {
        this.numeroSalida = numeroSalida;
        this.casillasSeguras = casillasSeguras != null
                ? new java.util.HashSet<>(casillasSeguras) : java.util.Collections.emptySet();
        if (casillasSalida != null && !casillasSalida.isEmpty()) {
            Map<Integer, String> nuevas = new HashMap<>();
            for (Map.Entry<String, Integer> e : casillasSalida.entrySet()) {
                nuevas.put(e.getValue(), e.getKey());
            }
            this.salidas = nuevas;
        } else {
            this.salidas = SALIDAS_POR_DEFECTO;
        }
        Map<String, Integer> nuevasPosiciones = posiciones != null
                ? new LinkedHashMap<>(posiciones) : new LinkedHashMap<>();
        boolean hayMovimiento = false;
        for (Map.Entry<String, Integer> ficha : nuevasPosiciones.entrySet()) {
            if (this.posiciones.containsKey(ficha.getKey())
                    && !this.posiciones.get(ficha.getKey()).equals(ficha.getValue())) {
                hayMovimiento = true;
                break;
            }
        }
        if (temporizadorAnimacion != null) {
            temporizadorAnimacion.stop();
            temporizadorAnimacion = null;
        }
        posicionesAnimacionDesde = hayMovimiento
                ? new LinkedHashMap<>(this.posiciones) : null;
        this.posiciones = nuevasPosiciones;
        this.coloresJugadores = coloresJugadores != null ? coloresJugadores : new HashMap<>();
        this.fichasSeleccionables = fichasSeleccionables != null ? fichasSeleccionables : Collections.emptyList();
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        if (hayMovimiento) {
            inicioAnimacion = System.nanoTime();
            temporizadorAnimacion = new Timer(16, e -> {
                if (System.nanoTime() - inicioAnimacion >= 620_000_000L) {
                    posicionesAnimacionDesde = null;
                    temporizadorAnimacion.stop();
                    temporizadorAnimacion = null;
                }
                repaint();
            });
            temporizadorAnimacion.start();
        }
        actualizarPulso();
        repaint();
    }
    
        /**
     * Cambia los colores con los que se pinta cada asiento (solo visual). Un
     * asiento que no este en el mapa conserva su color clasico.
     */
    public void setPaletaColores(Map<String, Color> nueva) {
        Map<String, Color> copia = nueva != null ? new HashMap<>(nueva) : new HashMap<>();
        if (!copia.equals(paleta)) {
            paleta = copia;
            repaint();
        }
    }

    /** Color con el que se dibuja el asiento: el de la paleta o, si no hay, el clasico. */
    Color colorDe(String asiento) {
        Color c = paleta.get(asiento);
        return c != null ? c : colorAwt(asiento);
    }

    /** Negro o blanco, el que mejor se lea sobre el fondo (para el numero de la ficha). */
    static Color textoSobre(Color fondo) {
        return luminancia(fondo) > 0.25 ? Color.BLACK : Color.WHITE;
    }

    /** Luminancia relativa (WCAG) entre 0 y 1. */
    static double luminancia(Color c) {
        return 0.2126 * canalLineal(c.getRed()) + 0.7152 * canalLineal(c.getGreen())
                + 0.0722 * canalLineal(c.getBlue());
    }

    private static double canalLineal(int valor) {
        double s = valor / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    // ==================================================================
    // GEOMETRÍA
    // ==================================================================

    private double u;          // tamaño de la unidad en píxeles
    private double ox, oy;     // esquina superior izquierda del tablero

    private double marco;      // grosor del marco crema

    private void calcularEscala() {
        double total = Math.min(getWidth(), getHeight());
        marco = total * 0.025;
        double lado = total - 2 * marco;
        u = lado / UNIDADES;
        ox = (getWidth() - lado) / 2;
        oy = (getHeight() - lado) / 2;
    }

    /** Celda del brazo de ARRIBA: col 0..2 (izq. a der.), fila 0..7 (borde a centro). */
    private Shape celdaBrazoArriba(int col, int fila) {
        double ancho = 7.0 / 3.0;
        if (fila < 7) {
            return new Rectangle2D.Double(7 + col * ancho, fila, ancho, 1);
        }
        double anchoInterno = 5.0 / 3.0; // la fila 7 se angosta hacia el centro
        Path2D p = new Path2D.Double();
        p.moveTo(7 + col * ancho, 7);
        p.lineTo(7 + (col + 1) * ancho, 7);
        p.lineTo(8 + (col + 1) * anchoInterno, 8);
        p.lineTo(8 + col * anchoInterno, 8);
        p.closePath();
        return p;
    }

    /** Rota una figura (en unidades) del brazo de arriba al brazo indicado y la pasa a píxeles. */
    private Shape enPixeles(Shape enUnidades, int brazo) {
        AffineTransform t = new AffineTransform();
        t.translate(ox, oy);
        t.scale(u, u);
        t.rotate(Math.toRadians(90 * brazo), UNIDADES / 2.0, UNIDADES / 2.0);
        return t.createTransformedShape(enUnidades);
    }

    private Shape celda(int brazo, int col, int fila) {
        return enPixeles(celdaBrazoArriba(col, fila), brazo);
    }

    /** Figura de la casilla 1..68. */
    private Shape casilla(int numero) {
        for (int brazo = 0; brazo < 4; brazo++) {
            int entrada = CASILLA_ENTRADA[brazo];
            for (int fila = 0; fila < 8; fila++) {
                if (numero == normalizar(entrada + 1 + fila)) {
                    return celda(brazo, 0, fila);
                }
                if (numero == normalizar(entrada - 1 - fila)) {
                    return celda(brazo, 2, fila);
                }
            }
            if (numero == entrada) {
                return celda(brazo, 1, 0);
            }
        }
        throw new IllegalArgumentException("Casilla inválida: " + numero);
    }

    /** Casilla k (1..7) del pasillo del color. */
    private Shape casillaPasillo(String color, int k) {
        return celda(brazoDeColor(color), 1, k);
    }

    private Shape meta(String color) {
        Path2D tri = new Path2D.Double();
        tri.moveTo(8, 8);
        tri.lineTo(13, 8);
        tri.lineTo(10.5, 10.5);
        tri.closePath();
        return enPixeles(tri, brazoDeColor(color));
    }

    /** Centro del círculo de salida (esquina) de cada color. */
    private Point2D centroBase(String color) {
        double c1 = 3.5, c2 = 17.5;
        double x, y;
        switch (color) {
            case "ROJO": x = c1; y = c1; break;
            case "AZUL": x = c2; y = c1; break;
            case "AMARILLO": x = c2; y = c2; break;
            default: x = c1; y = c2; break; // VERDE
        }
        return new Point2D.Double(ox + x * u, oy + y * u);
    }

    private static int brazoDeColor(String color) {
        for (int i = 0; i < COLOR_BRAZO.length; i++) {
            if (COLOR_BRAZO[i].equals(color)) {
                return i;
            }
        }
        return 0;
    }

    /** La fila más interna de cada brazo (8 casillas) tiene forma de trapecio. */
    private static boolean esTrapecio(int numero) {
        for (int entrada : CASILLA_ENTRADA) {
            if (numero == normalizar(entrada + 8) || numero == normalizar(entrada - 8)) {
                return true;
            }
        }
        return false;
    }

    private static int normalizar(int n) {
        return ((n - 1) % 68 + 68) % 68 + 1;
    }

    static Color colorAwt(String color) {
        if (color == null) {
            return Color.GRAY;
        }
        switch (color) {
            case "ROJO": return ROJO;
            case "AZUL": return AZUL;
            case "VERDE": return VERDE;
            case "AMARILLO": return AMARILLO;
            default: return Color.GRAY;
        }
    }

    // ==================================================================
    // DIBUJO
    // ==================================================================

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        calcularEscala();
        if (u <= 0) {
            g.dispose();
            return;
        }

        // Marco crema con borde oscuro
        double lado = UNIDADES * u;
        g.setColor(CREMA);
        g.fill(new java.awt.geom.RoundRectangle2D.Double(ox - marco, oy - marco, lado + 2 * marco, lado + 2 * marco, marco, marco));
        g.setColor(new Color(0x42, 0x2F, 0x33));
        g.setStroke(new BasicStroke((float) Math.max(1.5, marco * 0.25)));
        g.draw(new java.awt.geom.RoundRectangle2D.Double(ox - marco, oy - marco, lado + 2 * marco, lado + 2 * marco, marco, marco));
        g.setColor(Color.WHITE);
        g.fill(new Rectangle2D.Double(ox, oy, lado, lado));

        dibujarBases(g);
        dibujarCasillas(g);
        dibujarPasillosYMeta(g);
        g.setColor(new Color(0x42, 0x2F, 0x33));
        g.setStroke(new BasicStroke((float) Math.max(1.5, u * 0.08)));
        g.draw(new Rectangle2D.Double(ox, oy, lado, lado));
        dibujarFichas(g);
        g.dispose();
    }

    /** Cada esquina muestra el color del jugador y los cuatro lugares de sus fichas. */
    private void dibujarBases(Graphics2D g) {
        for (String color : COLOR_BRAZO) {
            Point2D c = centroBase(color);
            double x0 = c.getX() - 3.5 * u, y0 = c.getY() - 3.5 * u;
            Rectangle2D esquina = new Rectangle2D.Double(x0, y0, 7 * u, 7 * u);
            g.setColor(colorDe(color));
            g.fill(esquina);
            g.setColor(new Color(0x42, 0x2F, 0x33));
            g.setStroke(new BasicStroke((float) Math.max(1, u * 0.06)));
            g.draw(esquina);

            java.awt.geom.RoundRectangle2D blanco = new java.awt.geom.RoundRectangle2D.Double(
                    c.getX() - 2.2 * u, c.getY() - 2.2 * u, 4.4 * u, 4.4 * u, u * 0.8, u * 0.8);
            g.setColor(Color.WHITE);
            g.fill(blanco);
            g.setColor(new Color(0x42, 0x2F, 0x33));
            g.draw(blanco);

            // Lugares vacíos (las fichas en base se dibujan encima)
            int lugares = lugaresEnBase();
            for (int n = 0; n < lugares; n++) {
                Point2D p = lugarEnBase(c, n);
                double r = radioEnBase();
                g.setColor(Color.BLACK);
                g.fill(new Ellipse2D.Double(p.getX() - r, p.getY() - r, 2 * r, 2 * r));
            }
        }
    }

    /** Centro del lugar n dentro del cuadro blanco de la esquina (2x2 hasta 4 fichas, 3x2 con 5 o 6). */
    private Point2D lugarEnBase(Point2D centro, int n) {
        if (lugaresEnBase() > 4) {
            double dx = 1.35 * u, dy = 1.0 * u;
            int col = n % 3, fila = n / 3;
            return new Point2D.Double(centro.getX() + (col - 1) * dx, centro.getY() + (fila == 0 ? -dy : dy));
        }
        double d = 1.1 * u;
        return new Point2D.Double(centro.getX() + ((n % 2 == 0) ? -d : d), centro.getY() + ((n < 2) ? -d : d));
    }

    /** Lugares por base: 4, o 6 si la partida se configuró con 5 o 6 fichas. */
    private int lugaresEnBase() {
        int max = 4;
        for (String id : posiciones.keySet()) {
            max = Math.max(max, numeroFicha(id));
        }
        return max > 4 ? 6 : 4;
    }

    private double radioEnBase() {
        return u * (lugaresEnBase() > 4 ? 0.42 : 0.48);
    }

    private void dibujarCasillas(Graphics2D g) {
        g.setFont(getFont().deriveFont(Font.PLAIN, (float) (u * 0.42)));
        for (int n = 1; n <= 68; n++) {
            Shape s = casilla(n);
            String salida = salidas.get(n);
            boolean segura = esCasillaSegura(n);
            g.setColor(salida != null ? colorDe(salida) : segura ? DORADO_CLARO : Color.WHITE);
            g.fill(s);
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(1f));
            g.draw(s);

            Rectangle2D b = s.getBounds2D();
            double cx = b.getCenterX(), cy = b.getCenterY();
            if (salida != null) {
                dibujarMarcaSalida(g, s, cx, cy, salida);
            } else if (segura) {
                dibujarMarcaSegura(g, s, cx, cy);
            }

            if (!MOSTRAR_NUMEROS) {
                continue;
            }
            String txt = String.valueOf(n);
            FontMetrics fm = g.getFontMetrics();
            g.setColor(new Color(0x9A, 0x9A, 0x9A));
            boolean ancha = b.getWidth() > b.getHeight();
            double tx = ancha ? b.getX() + u * 0.15 : cx - fm.stringWidth(txt) / 2.0;
            double ty = ancha ? cy + fm.getAscent() / 2.5 : b.getY() + fm.getAscent() + u * 0.05;
            if (esTrapecio(n)) { // casillas junto al centro: número centrado
                tx = cx - fm.stringWidth(txt) / 2.0;
                ty = cy + fm.getAscent() / 2.5;
            }
            g.drawString(txt, (float) tx, (float) ty);
        }
    }

    /** Seguro: marco dorado interior y una estrella dorada dentro de un círculo. */
    private void dibujarMarcaSegura(Graphics2D g, Shape s, double cx, double cy) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(s);
        g2.setColor(DORADO);
        g2.setStroke(new BasicStroke((float) Math.max(1.5, u * 0.09)));
        g2.draw(s);
        g2.dispose();

        double r = u * 0.36;
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        g.setColor(DORADO);
        g.setStroke(new BasicStroke((float) Math.max(1.2, u * 0.06)));
        g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        Shape estrella = estrella(cx, cy, r * 0.78, r * 0.34);
        g.fill(estrella);
        g.setColor(TINTA);
        g.setStroke(new BasicStroke(0.8f));
        g.draw(estrella);
    }

    /** Salida: círculo blanco con el número del dado que se necesita para salir. */
    private void dibujarMarcaSalida(Graphics2D g, Shape s, double cx, double cy, String color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.clip(s);
        g2.setColor(new Color(255, 255, 255, 150));
        g2.setStroke(new BasicStroke((float) Math.max(1.5, u * 0.08)));
        g2.draw(s);
        g2.dispose();

        double r = u * 0.42;
        Ellipse2D circ = new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
        g.setColor(Color.WHITE);
        g.fill(circ);
        g.setColor(TINTA);
        g.setStroke(new BasicStroke((float) Math.max(1.2, u * 0.06)));
        g.draw(circ);
        dibujarPuntosDado(g, cx, cy, r * 0.62, numeroSalida, colorDe(color).darker());
    }

    /** Dibuja los puntos de una cara del dado (1..6) dentro de un cuadrado de medio lado m. */
    private void dibujarPuntosDado(Graphics2D g, double cx, double cy, double m, int valor, Color color) {
        double[][] pos;
        switch (valor) {
            case 1: pos = new double[][]{{0, 0}}; break;
            case 2: pos = new double[][]{{-1, -1}, {1, 1}}; break;
            case 3: pos = new double[][]{{-1, -1}, {0, 0}, {1, 1}}; break;
            case 4: pos = new double[][]{{-1, -1}, {1, -1}, {-1, 1}, {1, 1}}; break;
            case 5: pos = new double[][]{{-1, -1}, {1, -1}, {0, 0}, {-1, 1}, {1, 1}}; break;
            default: pos = new double[][]{{-1, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {1, 1}}; break;
        }
        double rp = m * 0.26;
        double paso = m * 0.62;
        g.setColor(color);
        for (double[] p : pos) {
            double x = cx + p[0] * paso, y = cy + p[1] * paso;
            g.fill(new Ellipse2D.Double(x - rp, y - rp, 2 * rp, 2 * rp));
        }
    }

    private static Shape estrella(double cx, double cy, double rExt, double rInt) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            double r = (i % 2 == 0) ? rExt : rInt;
            double x = cx + Math.cos(ang) * r, y = cy + Math.sin(ang) * r;
            if (i == 0) {
                p.moveTo(x, y);
            } else {
                p.lineTo(x, y);
            }
        }
        p.closePath();
        return p;
    }

    private boolean esCasillaSegura(int casilla) {
        if (!casillasSeguras.isEmpty()) {
            return casillasSeguras.contains(casilla);
        }
        int ala = (casilla - 1) / 17;
        int posicionEnAla = casilla - ala * 17;
        for (int i = 0; i < casillasSegurasPorAla; i++) {
            if (POSICIONES_SEGURAS_ALA[i] == posicionEnAla) {
                return true;
            }
        }
        return false;
    }

    private void dibujarPasillosYMeta(Graphics2D g) {
        g.setStroke(new BasicStroke(1f));
        for (String color : COLOR_BRAZO) {
            for (int k = 1; k <= 7; k++) {
                Shape s = casillaPasillo(color, k);
                g.setColor(colorDe(color));
                g.fill(s);
                g.setColor(Color.BLACK);
                g.draw(s);
            }
            Shape m = meta(color);
            g.setColor(colorDe(color));
            g.fill(m);
            g.setColor(Color.BLACK);
            g.draw(m);
        }
    }

    private void dibujarFichas(Graphics2D g) {
        fichasDibujadas.clear();

        // Agrupar fichas que comparten lugar para dibujarlas lado a lado
        Map<String, List<String>> porLugar = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : posiciones.entrySet()) {
            String color = coloresJugadores.get(dueno(e.getKey()));
            int pos = e.getValue();
            String lugar = (pos < 0 || pos > 68) ? color + ":" + pos : "C:" + pos;
            if (pos < 0) {
                lugar = e.getKey(); // en base cada ficha tiene su lugar fijo
            }
            porLugar.computeIfAbsent(lugar, x -> new ArrayList<>()).add(e.getKey());
        }

        double r = u * 0.4;
        List<FichaADibujar> debajo = new ArrayList<>();
        List<FichaADibujar> encima = new ArrayList<>();
        for (List<String> grupo : porLugar.values()) {
            for (int i = 0; i < grupo.size(); i++) {
                String id = grupo.get(i);
                String color = coloresJugadores.get(dueno(id));
                int posicion = posiciones.get(id);
                Point2D p = centroFicha(id, color, posicion, i, grupo.size());
                if (p == null) {
                    continue;
                }
                Integer posicionAnterior = posicionesAnimacionDesde == null
                        ? null : posicionesAnimacionDesde.get(id);
                if (posicionAnterior != null && posicionAnterior != posicion) {
                    double progreso = Math.min(1.0,
                            (System.nanoTime() - inicioAnimacion) / 620_000_000.0);
                    p = puntoAnimado(id, color, posicionAnterior, posicion, i, grupo.size(), progreso);
                }
                double rf = posiciones.get(id) < 0 ? radioEnBase() : r;
                fichasDibujadas.put(id, new Ellipse2D.Double(p.getX() - rf, p.getY() - rf, 2 * rf, 2 * rf));
                boolean seleccionable = fichasSeleccionables.contains(id);
                FichaADibujar f = new FichaADibujar(id, color, p, rf, seleccionable);
                (seleccionable ? encima : debajo).add(f);
            }
        }

        // Las que se pueden mover van encima para que nada las tape.
        String duenoEnTurno = fichasSeleccionables.isEmpty() ? null : dueno(fichasSeleccionables.get(0));
        double pulso = 0.5 + 0.5 * Math.sin((System.nanoTime() / 1e9) * 2 * Math.PI / 1.1);
        for (FichaADibujar f : debajo) {
            // Mientras eliges, tus fichas que no pueden moverse se ven apagadas.
            boolean apagada = duenoEnTurno != null && duenoEnTurno.equals(dueno(f.id));
            dibujarFicha(g, f, false, apagada, pulso);
        }
        for (FichaADibujar f : encima) {
            dibujarFicha(g, f, true, false, pulso);
        }
    }

    /** Datos de una ficha ya ubicada, para dibujarla en el orden correcto. */
    private static final class FichaADibujar {
        final String id;
        final String color;
        final Point2D centro;
        final double radio;
        final boolean seleccionable;

        FichaADibujar(String id, String color, Point2D centro, double radio, boolean seleccionable) {
            this.id = id;
            this.color = color;
            this.centro = centro;
            this.radio = radio;
            this.seleccionable = seleccionable;
        }
    }

    /**
     * Ficha con volumen: sombra, cuerpo con degradado, borde, disco central con
     * el número y un brillo. Las que se pueden mover llevan un halo dorado que
     * late y un anillo; las propias que no se pueden mover se ven apagadas.
     */
    private void dibujarFicha(Graphics2D g0, FichaADibujar f, boolean seleccionable,
            boolean apagada, double pulso) {
        Graphics2D g = (Graphics2D) g0.create();
        double cx = f.centro.getX(), cy = f.centro.getY(), r = f.radio;
        Color base = colorDe(f.color);
        if (apagada) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        }

        if (seleccionable) {
            double rh = r * (1.75 + 0.35 * pulso);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) rh,
                    new float[]{0.45f, 1f},
                    new Color[]{new Color(0xFF, 0xD7, 0x4A, 150 + (int) (90 * pulso)), new Color(0xFF, 0xD7, 0x4A, 0)}));
            g.fill(circulo(cx, cy, rh));
        }

        // Sombra
        g.setColor(new Color(0, 0, 0, 85));
        g.fill(circulo(cx + r * 0.08, cy + r * 0.2, r));

        // Cuerpo con volumen
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx - r * 0.35, cy - r * 0.4), (float) (r * 1.6),
                new float[]{0f, 0.55f, 1f},
                new Color[]{mezclar(base, Color.WHITE, 0.45), base, mezclar(base, Color.BLACK, 0.35)}));
        g.fill(circulo(cx, cy, r));
        g.setColor(mezclar(base, Color.BLACK, 0.55));
        g.setStroke(new BasicStroke((float) Math.max(1.2, r * 0.1)));
        g.draw(circulo(cx, cy, r));

        // Disco central hundido con el número
        double ri = r * 0.6;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx + ri * 0.3, cy + ri * 0.35), (float) (ri * 1.5),
                new float[]{0f, 1f},
                new Color[]{mezclar(base, Color.WHITE, 0.2), mezclar(base, Color.BLACK, 0.15)}));
        g.fill(circulo(cx, cy, ri));
        g.setColor(new Color(0, 0, 0, 70));
        g.setStroke(new BasicStroke((float) Math.max(0.8, r * 0.06)));
        g.draw(circulo(cx, cy, ri));

        // Brillo
        g.setColor(new Color(255, 255, 255, 110));
        g.fill(new Ellipse2D.Double(cx - r * 0.62, cy - r * 0.78, r * 0.75, r * 0.42));

        String num = f.id.substring(f.id.lastIndexOf('F') + 1);
        g.setFont(getFont().deriveFont(Font.BOLD, (float) (r * 1.0)));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(textoSobre(base));
        g.drawString(num, (float) (cx - fm.stringWidth(num) / 2.0), (float) (cy + fm.getAscent() / 2.8));

        if (seleccionable) {
            // Anillo dorado que late alrededor de la ficha
            double ra = r * (1.2 + 0.12 * pulso);
            g.setColor(new Color(0x5A, 0x3A, 0x00, 160));
            g.setStroke(new BasicStroke((float) Math.max(3, r * 0.3)));
            g.draw(circulo(cx, cy, ra));
            g.setColor(new Color(0xFF, 0xD7, 0x4A));
            g.setStroke(new BasicStroke((float) Math.max(2, r * 0.18)));
            g.draw(circulo(cx, cy, ra));

            // Flecha dorada que rebota encima: "esta se puede mover"
            double ancho = r * 1.35;
            double alto = r * 1.05;
            double punta = cy - ra - r * 0.1 - r * 0.45 * pulso;
            Path2D flecha = new Path2D.Double();
            flecha.moveTo(cx, punta);
            flecha.lineTo(cx - ancho / 2, punta - alto);
            flecha.lineTo(cx + ancho / 2, punta - alto);
            flecha.closePath();
            g.setColor(new Color(0xFF, 0xD7, 0x4A));
            g.fill(flecha);
            g.setColor(new Color(0x5A, 0x3A, 0x00));
            g.setStroke(new BasicStroke((float) Math.max(1.2, r * 0.1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(flecha);
        }
        g.dispose();
    }

    private static Ellipse2D circulo(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
    }

    private static Color mezclar(Color a, Color b, double t) {
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Mientras haya fichas para elegir, el tablero se repinta para que el halo lata. */
    private void actualizarPulso() {
        boolean hay = !fichasSeleccionables.isEmpty();
        if (hay && temporizadorPulso == null) {
            temporizadorPulso = new Timer(33, e -> repaint());
            temporizadorPulso.start();
        } else if (!hay && temporizadorPulso != null) {
            temporizadorPulso.stop();
            temporizadorPulso = null;
        }
    }

    @Override
    public void removeNotify() {
        if (temporizadorPulso != null) {
            temporizadorPulso.stop();
            temporizadorPulso = null;
        }
        super.removeNotify();
    }

    private Point2D puntoAnimado(String id, String color, int inicio, int fin,
            int indiceGrupo, int totalGrupo, double progreso) {
        List<Integer> ruta = rutaMovimiento(inicio, fin, color);
        if (ruta.size() < 2) {
            return centroFicha(id, color, fin, indiceGrupo, totalGrupo);
        }
        double avance = progreso * (ruta.size() - 1);
        int segmento = Math.min((int) avance, ruta.size() - 2);
        double fraccion = avance - segmento;
        fraccion = fraccion * fraccion * (3 - 2 * fraccion);
        Point2D desde = centroFicha(id, color, ruta.get(segmento), indiceGrupo, totalGrupo);
        Point2D hasta = centroFicha(id, color, ruta.get(segmento + 1), indiceGrupo, totalGrupo);
        return new Point2D.Double(
                desde.getX() + (hasta.getX() - desde.getX()) * fraccion,
                desde.getY() + (hasta.getY() - desde.getY()) * fraccion);
    }

    private List<Integer> rutaMovimiento(int inicio, int fin, String color) {
        List<Integer> ruta = new ArrayList<>();
        ruta.add(inicio);
        if (inicio < 0 || fin < 0 || inicio == fin || inicio == 76) {
            if (inicio != fin) {
                ruta.add(fin);
            }
            return ruta;
        }
        if (inicio >= 69 && inicio <= 75) {
            int paso = fin < inicio ? -1 : 1;
            for (int posicion = inicio + paso; paso > 0 ? posicion <= fin : posicion >= fin; posicion += paso) {
                ruta.add(posicion);
            }
            return ruta;
        }
        if (inicio <= 68 && fin <= 68) {
            int posicion = inicio;
            while (posicion != fin) {
                posicion = posicion == 68 ? 1 : posicion + 1;
                ruta.add(posicion);
            }
            return ruta;
        }
        if (inicio <= 68 && fin >= 69) {
            int entrada = entradaDeColor(color);
            int posicion = inicio;
            while (posicion != entrada) {
                posicion = posicion == 68 ? 1 : posicion + 1;
                ruta.add(posicion);
            }
            for (int casilla = 69; casilla <= Math.min(fin, 75); casilla++) {
                ruta.add(casilla);
            }
            if (fin == 76) {
                ruta.add(76);
            }
            return ruta;
        }
        ruta.add(fin);
        return ruta;
    }

    private static int entradaDeColor(String color) {
        switch (color) {
            case "ROJO": return 34;
            case "AZUL": return 17;
            case "AMARILLO": return 68;
            case "VERDE": return 51;
            default: return -1;
        }
    }

    private Point2D centroFicha(String id, String color, int pos, int indice, int total) {
        if (color == null) {
            return null;
        }
        if (pos < 0) { // en base: su lugar dentro del cuadro blanco
            return lugarEnBase(centroBase(color), Math.floorMod(numeroFicha(id) - 1, lugaresEnBase()));
        }
        Shape s;
        if (pos <= 68) {
            s = casilla(pos);
        } else if (pos < 76) {
            s = casillaPasillo(color, pos - 68);
        } else {
            s = meta(color);
        }
        Rectangle2D b = s.getBounds2D();
        double cx = b.getCenterX(), cy = b.getCenterY();
        if (pos == 76) { // centro del triángulo
            int brazo = brazoDeColor(color);
            double dc = 1.2 * u;
            double[][] dir = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
            cx = ox + 10.5 * u + dir[brazo][0] * dc;
            cy = oy + 10.5 * u + dir[brazo][1] * dc;
        }
        if (total > 1) {
            boolean ancha = b.getWidth() >= b.getHeight();
            double paso = u * 0.85;
            double desp = (indice - (total - 1) / 2.0) * paso;
            if (ancha) {
                cx += desp;
            } else {
                cy += desp;
            }
        }
        return new Point2D.Double(cx, cy);
    }

    private static String dueno(String idFicha) {
        int i = idFicha.lastIndexOf("_F");
        return i > 0 ? idFicha.substring(0, i) : idFicha;
    }

    private static int numeroFicha(String idFicha) {
        try {
            return Integer.parseInt(idFicha.substring(idFicha.lastIndexOf("_F") + 2));
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}
