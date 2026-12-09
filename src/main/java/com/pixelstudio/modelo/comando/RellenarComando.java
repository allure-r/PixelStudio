package com.pixelstudio.modelo.comando;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

import com.pixelstudio.modelo.Lienzo;

public class RellenarComando extends ComandoInstantanea {
    private final int fila;
    private final int columna;

    public RellenarComando(Lienzo lienzo, int fila, int columna, Color[][] resultado) {
        super(lienzo, resultado);
        this.fila = fila;
        this.columna = columna;
    }

    @Override
    public String descripcion() {
        return "Rellenar zona desde (" + fila + ", " + columna + ")";
    }

    public static Color[][] calcular(Lienzo lienzo, int fila, int columna, Color nuevoColor) {
        if (!lienzo.esPosicionValida(fila, columna)) {
            return null;
        }
        Color objetivo = lienzo.getColorPixel(fila, columna);
        if (Objects.equals(objetivo, nuevoColor)) {
            return null;
        }
        Color[][] resultado = lienzo.copiarContenido();
        boolean[][] visitado = new boolean[Lienzo.FILAS][Lienzo.COLUMNAS];
        Deque<int[]> pendientes = new ArrayDeque<>();
        pendientes.push(new int[] {fila, columna});
        visitado[fila][columna] = true;
        int[][] vecinos = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!pendientes.isEmpty()) {
            int[] actual = pendientes.pop();
            resultado[actual[0]][actual[1]] = nuevoColor;
            for (int[] d : vecinos) {
                int f = actual[0] + d[0];
                int c = actual[1] + d[1];
                if (lienzo.esPosicionValida(f, c) && !visitado[f][c] && Objects.equals(lienzo.getColorPixel(f, c), objetivo)) {
                    visitado[f][c] = true;
                    pendientes.push(new int[] {f, c});
                }
            }
        }
        return resultado;
    }
}