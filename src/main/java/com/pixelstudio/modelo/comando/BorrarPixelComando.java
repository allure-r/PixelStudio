package com.pixelstudio.modelo.comando;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;

public class BorrarPixelComando implements Comando {
    private final Lienzo lienzo;
    private final int fila;
    private final int columna;
    private final Color colorAnterior;

    public BorrarPixelComando(Lienzo lienzo, int fila, int columna) {
        this.lienzo = lienzo;
        this.fila = fila;
        this.columna = columna;
        this.colorAnterior = lienzo.getColorPixel(fila, columna);
    }

    @Override
    public void ejecutar() {
        lienzo.establecerPixel(fila, columna, null);
    }

    @Override
    public void deshacer() {
        lienzo.establecerPixel(fila, columna, colorAnterior);
    }

    @Override
    public String descripcion() {
        return "Borrar píxel (" + fila + ", " + columna + ")";
    }
}