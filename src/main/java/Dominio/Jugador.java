/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dominio;

import java.util.List;
import java.util.ArrayList;

/**
 *
 * @author Jesús
 */
public class Jugador {
    private String idJugador;
    private String nombre;
    private String avatar;
    private ColorJugador color;
    private List<Ficha> fichas;

    public Jugador(String idJugador, String nombre, String avatar, ColorJugador color) {
        this(idJugador, nombre, avatar, color, 4);
    }

    public Jugador(String idJugador, String nombre, String avatar, ColorJugador color, int numeroFichas) {
        if (numeroFichas < 3 || numeroFichas > 6) {
            throw new IllegalArgumentException("Cada jugador debe tener entre 3 y 6 fichas");
        }
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.avatar = avatar;
        this.color = color;
        this.fichas = new ArrayList<>();
        
        for (int i = 1; i <= numeroFichas; i++) {
            // Le pasamos el color a cada ficha al momento de crearla
            this.fichas.add(new Ficha(idJugador + "_F" + i, color)); 
        }
    }

    public List<Ficha> obtenerFichas() {
        return this.fichas;
    }

    public int obtenerCantidadFichasEnMeta() {
        int contador = 0;
        for (Ficha ficha : fichas) {
            if ("EN_META".equals(ficha.getEstado())) {
                contador++;
            }
        }
        return contador;
    }

    public boolean tieneTodasLasFichasEnMeta() {
        return obtenerCantidadFichasEnMeta() == fichas.size();
    }

    // Getters y Setters tradicionales
    public String getIdJugador() { return idJugador; }
    public String getNombre() { return nombre; }
    public String getAvatar() { return avatar; }
    public ColorJugador getColor() { return color; }
}
