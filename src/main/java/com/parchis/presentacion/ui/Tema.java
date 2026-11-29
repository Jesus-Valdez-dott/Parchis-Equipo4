package com.parchis.presentacion.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.io.InputStream;

/**
 * Sistema de diseño "Noche de Parchís": paleta de colores, tipografías,
 * espaciados, radios y utilidades de renderizado reutilizables.
 */
public final class Tema {

    // Paleta principal
    public static final Color FONDO = new Color(0x1E, 0x0A, 0x24);
    public static final Color FONDO_CENTRO = new Color(0x2D, 0x10, 0x36);
    public static final Color TARJETA_FONDO = new Color(0x3B, 0x17, 0x47, 153); // ~60% opacidad
    public static final Color DORADO = new Color(0xE9, 0xAE, 0x5E);
    public static final Color DORADO_HOVER = new Color(0xF5, 0xC7, 0x7E);
    public static final Color DORADO_OSC = new Color(0xA8, 0x70, 0x1F);
    public static final Color TEXTO_CLARO = new Color(0xFF, 0xF4, 0xE0);
    public static final Color TEXTO_SUAVE = new Color(0xD2, 0xBE, 0xD8);
    public static final Color TEXTO_OSC = new Color(0x2A, 0x12, 0x00);

    // Colores de jugador
    public static final Color ROJO = new Color(0xE5, 0x39, 0x35);
    public static final Color AZUL = new Color(0x1E, 0x88, 0xE5);
    public static final Color VERDE = new Color(0x43, 0xA0, 0x47);
    public static final Color AMARILLO = new Color(0xFD, 0xD8, 0x35);

    // Estados
    public static final Color ERROR = new Color(0xFF, 0x5A, 0x5F);
    public static final Color EXITO = new Color(0x3D, 0xDC, 0x97);
    public static final Color INFO = new Color(0x5B, 0xC0, 0xEB);

    // Espaciados y radios
    public static final int ESP_8 = 8;
    public static final int ESP_16 = 16;
    public static final int ESP_24 = 24;
    public static final int ESP_32 = 32;
    public static final int RADIO_TARJETA = 16;
    public static final int RADIO_CAMPO = 12;

    // Fuentes base cargadas desde /resources
    private static final Font BASE_TITULO = cargarFuente("/fuentes/LilitaOne-Regular.ttf", Font.BOLD, "SansSerif");
    private static final Font BASE_TEXTO_REG = cargarFuenteOpcional(
            new String[]{"/fuentes/Nunito-Regular.ttf", "/fuentes/Roboto-Regular.ttf"}, Font.PLAIN, "SansSerif");
    private static final Font BASE_TEXTO_BOLD = cargarFuenteOpcional(
            new String[]{"/fuentes/Nunito-Bold.ttf", "/fuentes/Roboto-Bold.ttf"}, Font.BOLD, "SansSerif");

    private Tema() {
    }

    public static Font fuenteTitulo(float size) {
        return BASE_TITULO.deriveFont(Font.PLAIN, size);
    }

    public static Font fuenteTexto(float size, boolean bold) {
        return (bold ? BASE_TEXTO_BOLD : BASE_TEXTO_REG).deriveFont(bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static Font tituloPrincipal() {
        return fuenteTitulo(48f);
    }

    public static Font subtitulo() {
        return fuenteTexto(22f, false);
    }

    public static Font boton() {
        return fuenteTexto(20f, true);
    }

    public static Font etiqueta() {
        return fuenteTexto(15f, true);
    }

    public static Font ayuda() {
        return fuenteTexto(13f, false);
    }

    public static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static Font cargarFuente(String ruta, int estiloFallback, String nombreFallback) {
        try (InputStream is = Tema.class.getResourceAsStream(ruta)) {
            if (is != null) {
                Font f = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                return f;
            }
        } catch (Exception ignored) {
        }
        return new Font(nombreFallback, estiloFallback, 16);
    }

    private static Font cargarFuenteOpcional(String[] rutas, int estiloFallback, String nombreFallback) {
        for (String ruta : rutas) {
            try (InputStream is = Tema.class.getResourceAsStream(ruta)) {
                if (is != null) {
                    Font f = Font.createFont(Font.TRUETYPE_FONT, is);
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
                    return f;
                }
            } catch (Exception ignored) {
            }
        }
        return new Font(nombreFallback, estiloFallback, 16);
    }
}
