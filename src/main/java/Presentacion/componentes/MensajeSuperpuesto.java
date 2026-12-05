package Presentacion.componentes;

import Presentacion.estilo.Estilo;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Recuadro semitransparente con texto grande encima del tablero
 * (p. ej. "Sabrosuras3000 obtiene 20 movimientos de recompensa...").
 * Está oculto hasta que se llama mostrar().
 *
 * @author Equipo 4
 */
public class MensajeSuperpuesto extends JComponent implements Escalable {

    private static final long serialVersionUID = 1L;
    private static final int INTERVALO_ANIMACION_MS = 16;
    private static final int DURACION_ENTRADA_MS = 240;
    private static final int DURACION_SALIDA_MS = 180;

    private String texto = "";
    private double escala = 1;
    private double opacidad = 1;
    private double desplazamientoY;
    private double escalaAnimacion = 1;
    private long inicioAnimacion;
    private boolean saliendo;
    private Timer temporizadorOcultar;
    private Timer temporizadorAnimacion;

    public MensajeSuperpuesto() {
        setOpaque(false);
        setVisible(false);
    }

    /** Muestra el mensaje; si milisegundos > 0 se oculta solo después de ese tiempo. */
    public void mostrar(String mensaje, int milisegundos) {
        if (this.texto.equals(mensaje) && isVisible() && !saliendo) {
            reprogramarOcultado(milisegundos);
            return;
        }
        this.texto = mensaje;
        detenerTemporizadores();
        saliendo = false;
        opacidad = 0;
        desplazamientoY = 18 * escala;
        escalaAnimacion = 0.94;
        setVisible(true);
        iniciarAnimacion();
        reprogramarOcultado(milisegundos);
    }

    public void ocultar() {
        detenerTemporizadores();
        setVisible(false);
    }

    private void reprogramarOcultado(int milisegundos) {
        if (temporizadorOcultar != null) {
            temporizadorOcultar.stop();
            temporizadorOcultar = null;
        }
        if (milisegundos > 0) {
            temporizadorOcultar = new Timer(milisegundos, e -> iniciarSalida());
            temporizadorOcultar.setRepeats(false);
            temporizadorOcultar.start();
        }
    }

    private void iniciarAnimacion() {
        inicioAnimacion = System.nanoTime();
        if (temporizadorAnimacion != null) {
            temporizadorAnimacion.stop();
        }
        temporizadorAnimacion = new Timer(INTERVALO_ANIMACION_MS, e -> actualizarAnimacion());
        temporizadorAnimacion.start();
    }

    private void iniciarSalida() {
        temporizadorOcultar = null;
        saliendo = true;
        iniciarAnimacion();
    }

    private void actualizarAnimacion() {
        long transcurrido = (System.nanoTime() - inicioAnimacion) / 1_000_000L;
        int duracion = saliendo ? DURACION_SALIDA_MS : DURACION_ENTRADA_MS;
        double progreso = Math.min(1, transcurrido / (double) duracion);
        if (saliendo) {
            opacidad = 1 - progreso;
            desplazamientoY = -8 * escala * progreso;
            escalaAnimacion = 1 - 0.025 * progreso;
        } else {
            double suave = 1 - Math.pow(1 - progreso, 3);
            double rebote = progreso >= 1 ? 1 : suave + 0.035 * Math.sin(progreso * Math.PI);
            opacidad = progreso;
            desplazamientoY = 18 * escala * (1 - suave);
            escalaAnimacion = 0.94 + 0.06 * rebote;
        }
        repaint();
        if (progreso >= 1) {
            temporizadorAnimacion.stop();
            temporizadorAnimacion = null;
            if (saliendo) {
                setVisible(false);
            } else {
                opacidad = 1;
                desplazamientoY = 0;
                escalaAnimacion = 1;
            }
        }
    }

    private void detenerTemporizadores() {
        if (temporizadorOcultar != null) {
            temporizadorOcultar.stop();
            temporizadorOcultar = null;
        }
        if (temporizadorAnimacion != null) {
            temporizadorAnimacion.stop();
            temporizadorAnimacion = null;
        }
    }

    @Override
    public void escalar(double escala) {
        this.escala = escala;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Estilo.suavizar(g);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                (float) Math.max(0, Math.min(1, opacidad))));
        AffineTransform transformacion = new AffineTransform();
        transformacion.translate(getWidth() / 2.0, getHeight() / 2.0 + desplazamientoY);
        transformacion.scale(escalaAnimacion, escalaAnimacion);
        transformacion.translate(-getWidth() / 2.0, -getHeight() / 2.0);
        g.transform(transformacion);
        g.setColor(new Color(0xD9, 0xD9, 0xDE, 200));
        g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 22 * escala, 22 * escala));
        g.setFont(Estilo.fuenteNegrita((float) (34 * escala)));
        FontMetrics fm = g.getFontMetrics();
        List<String> lineas = partir(texto, fm, getWidth() * 0.9);
        double alto = fm.getHeight() * lineas.size();
        double y = (getHeight() - alto) / 2 + fm.getAscent();
        g.setColor(Color.BLACK);
        for (String l : lineas) {
            g.drawString(l, (float) ((getWidth() - fm.stringWidth(l)) / 2.0), (float) y);
            y += fm.getHeight();
        }
        g.dispose();
    }

    private static List<String> partir(String texto, FontMetrics fm, double ancho) {
        List<String> lineas = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String palabra : texto.split(" ")) {
            String prueba = actual.length() == 0 ? palabra : actual + " " + palabra;
            if (fm.stringWidth(prueba) > ancho && actual.length() > 0) {
                lineas.add(actual.toString());
                actual = new StringBuilder(palabra);
            } else {
                actual = new StringBuilder(prueba);
            }
        }
        if (actual.length() > 0) {
            lineas.add(actual.toString());
        }
        return lineas;
    }
}
