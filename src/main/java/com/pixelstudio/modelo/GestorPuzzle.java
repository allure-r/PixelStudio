package com.pixelstudio.modelo;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorPuzzle {
    private List<PiezaPuzzle> piezas;
    private int filas;
    private int columnas;

    public GestorPuzzle() {
        piezas = new ArrayList<>();
        filas = 3;
        columnas = 3;
    }

    public void dividirImagen(BufferedImage imagen, int filas, int columnas) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }
        if (filas < 2 || columnas < 2) {
            throw new IllegalArgumentException("El rompecabezas debe tener al menos 2 filas y 2 columnas.");
        }
        if (imagen.getWidth() < columnas || imagen.getHeight() < filas) {
            throw new IllegalArgumentException("La imagen es demasiado pequeña para esta dificultad.");
        }
        this.filas = filas;
        this.columnas = columnas;

        piezas.clear();

        for (int fila = 0; fila < filas; fila++) {
            for (int columna = 0; columna < columnas; columna++) {
                int xInicial = columna * imagen.getWidth() / columnas;
                int xFinal = (columna + 1) * imagen.getWidth() / columnas;
                int yInicial = fila * imagen.getHeight() / filas;
                int yFinal = (fila + 1) * imagen.getHeight() / filas;
                int anchoPieza = xFinal - xInicial;
                int altoPieza = yFinal - yInicial;

                BufferedImage imagenPieza = new BufferedImage(anchoPieza, altoPieza, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = imagenPieza.createGraphics();

                g.drawImage(imagen, 0, 0, anchoPieza, altoPieza, xInicial, yInicial, xFinal, yFinal, null);
                g.dispose();

                PiezaPuzzle pieza = new PiezaPuzzle(imagenPieza, fila, columna);
                piezas.add(pieza);
            }
        }
    }

    public void mezclarPiezas() {
        if (piezas.isEmpty()) {
            return;
        }
        Collections.shuffle(piezas);
        asignarPosiciones();
        if (estaResuelto()) {
            Collections.rotate(piezas, 1);
            asignarPosiciones();
        }
    }

    private void asignarPosiciones() {
        for (int i = 0; i < piezas.size(); i++) {
            int fila = i / columnas;
            int columna = i % columnas;
            piezas.get(i).setPosicionActual(fila, columna);
        }
    }

    public boolean estaResuelto() {
        if (piezas.isEmpty()) {
            return false;
        }
        for (PiezaPuzzle pieza : piezas) {
            if (!pieza.estaEnPosicionCorrecta()) {
                return false;
            }
        }
        return true;
    }

    public List<PiezaPuzzle> getPiezas() {
        return new ArrayList<>(piezas);
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getCantidadPiezas() {
        return piezas.size();
    }

    public void limpiarPuzzle() {
        piezas.clear();
    }
}