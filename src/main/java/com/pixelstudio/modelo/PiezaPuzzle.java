package com.pixelstudio.modelo;

import java.awt.image.BufferedImage;

public class PiezaPuzzle {
    private BufferedImage imagen;
    private int filaCorrecta;
    private int columnaCorrecta;
    private int filaActual;
    private int columnaActual;

    public PiezaPuzzle(BufferedImage imagen, int fila, int columna) {
        this.imagen = imagen;
        this.filaCorrecta = fila;
        this.columnaCorrecta = columna;
        this.filaActual = fila;
        this.columnaActual = columna;
    }

    public BufferedImage getImagen() {
        return imagen;
    }

    public int getFilaCorrecta() {
        return filaCorrecta;
    }

    public int getColumnaCorrecta() {
        return columnaCorrecta;
    }

    public int getFilaActual() {
        return filaActual;
    }

    public int getColumnaActual() {
        return columnaActual;
    }

    public void setPosicionActual(int fila, int columna) {
        this.filaActual = fila;
        this.columnaActual = columna;
    }

    public boolean estaEnPosicionCorrecta() {
        return filaActual == filaCorrecta && columnaActual == columnaCorrecta;
    }
}