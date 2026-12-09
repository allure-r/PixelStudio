package com.pixelstudio.modelo.estrategia;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class EstrategiaPixelado implements EstrategiaPixelArt {
    @Override
    public String getNombre() {
        return "Pixelado";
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
        int nuevoAncho = Math.max(1, ancho / tamanoPixel);
        int nuevoAlto = Math.max(1, alto / tamanoPixel);
        BufferedImage imagenReducida = new BufferedImage(nuevoAncho, nuevoAlto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gReducido = imagenReducida.createGraphics();
        gReducido.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        gReducido.drawImage(imagen, 0, 0, nuevoAncho, nuevoAlto, null);
        gReducido.dispose();
        BufferedImage imagenPixelada = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gPixelado = imagenPixelada.createGraphics();
        gPixelado.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        gPixelado.drawImage(imagenReducida, 0, 0, ancho, alto, null);
        gPixelado.dispose();
        return imagenPixelada;
    }
}