package com.pixelstudio.modelo.estrategia;

import java.awt.image.BufferedImage;

public class EstrategiaColoresReducidos implements EstrategiaPixelArt {
    @Override
    public String getNombre() {
        return "Colores reducidos";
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
        BufferedImage imagenReducida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int color = imagen.getRGB(x, y);
                int alfa = (color >> 24) & 0xFF;
                int rojo = (color >> 16) & 0xFF;
                int verde = (color >> 8) & 0xFF;
                int azul = color & 0xFF;
                rojo = reducirColor(rojo);
                verde = reducirColor(verde);
                azul = reducirColor(azul);
                int nuevoColor =
                    (alfa << 24) |
                    (rojo << 16) |
                    (verde << 8) |
                    azul;
                imagenReducida.setRGB(x,y,nuevoColor);
            }
        }
        EstrategiaPixelado pixelado = new EstrategiaPixelado();
        return pixelado.convertir(imagenReducida, tamanoPixel);
    }

    private int reducirColor(int valor) {
        int niveles = 4;
        int nuevoValor = Math.round(valor / 255.0f * (niveles - 1));
        return Math.round(nuevoValor * 255.0f / (niveles - 1));
    }
}