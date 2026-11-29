package com.parchis.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tablero de Parchís con 68 casillas perimetrales y casillas seguras
 * distribuidas uniformemente en las 4 alas.
 */
public class Tablero {

    public static final int TOTAL_CASILLAS = 68;
    private static final int CASILLAS_POR_ALA = 17;
    private static final int[] POSICIONES_SEGURAS_ALA = {5, 12, 17, 1, 8};

    private final List<Casilla> casillas;
    private final int numCasillasSegurasPorAla;

    public Tablero(int segurasPorAla) {
        this.numCasillasSegurasPorAla = segurasPorAla;
        this.casillas = new ArrayList<>(TOTAL_CASILLAS);
        generarCasillas();
    }

    public final void generarCasillas() {
        casillas.clear();
        Set<Integer> seguras = calcularIndicesSeguros(numCasillasSegurasPorAla);
        for (int i = 1; i <= TOTAL_CASILLAS; i++) {
            casillas.add(new Casilla(i, seguras.contains(i)));
        }
    }

    private Set<Integer> calcularIndicesSeguros(int segurasPorAla) {
        Set<Integer> seguras = new HashSet<>();
        int cantidad = Math.max(0, Math.min(segurasPorAla, POSICIONES_SEGURAS_ALA.length));
        for (int ala = 0; ala < 4; ala++) {
            int base = ala * CASILLAS_POR_ALA;
            for (int k = 0; k < cantidad; k++) {
                seguras.add(base + POSICIONES_SEGURAS_ALA[k]);
            }
        }
        return seguras;
    }

    public List<Casilla> getCasillas() {
        return Collections.unmodifiableList(casillas);
    }

    public int getNumCasillasSegurasPorAla() {
        return numCasillasSegurasPorAla;
    }
}
