package com.pixelstudio.modelo.comando;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;

public class DibujarPixelComando implements Comando {
    private final Lienzo lienzo;
    private final int fila;
    private final int columna;
    private final Color nuevoColor;
    private final Color colorAnterior;

    public DibujarPixelComando(Lienzo lienzo, int fila, int columna, Color nuevoColor) {
        this.lienzo = lienzo;
        this.fila = fila;
        this.columna = columna;
        this.nuevoColor = nuevoColor;
        this.colorAnterior = lienzo.getColorPixel(fila, columna);
    }

    @Override
    public void ejecutar() {
        lienzo.establecerPixel(fila, columna, nuevoColor);
    }

    @Override
    public void deshacer() {
        lienzo.establecerPixel(fila, columna, colorAnterior);
    }

    @Override
    public String descripcion() {
        return "Dibujar píxel (" + fila + ", " + columna + ")";
    }
}