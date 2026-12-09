package com.pixelstudio.modelo.estrategia;

import java.awt.image.BufferedImage;

public class EstrategiaEscalaGrises implements EstrategiaPixelArt {
    @Override
    public String getNombre() {
        return "Escala de grises";
    }
    @Override
    public String toString() {
        return getNombre();
    }
    @Override
    public BufferedImage convertir(BufferedImage imagen, int tamanoPixel) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }
        if (tamanoPixel < 1) {
            throw new IllegalArgumentException("El tamaño del píxel debe ser mayor que cero.");
        }
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        BufferedImage imagenGrises = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int color = imagen.getRGB(x, y);
                int alfa = (color >> 24) & 0xFF;
                int rojo = (color >> 16) & 0xFF;
                int verde = (color >> 8) & 0xFF;
                int azul = color & 0xFF;
                int gris = (int) (
                	0.299 * rojo +
                    0.587 * verde +
                    0.114 * azul
                );
                int nuevoColor =
                    (alfa << 24) |
                    (gris << 16) |
                    (gris << 8) |
                    gris;
                imagenGrises.setRGB(x, y, nuevoColor);
            }
        }
        EstrategiaPixelado pixelado = new EstrategiaPixelado();
        return pixelado.convertir(imagenGrises, tamanoPixel);
    }
}