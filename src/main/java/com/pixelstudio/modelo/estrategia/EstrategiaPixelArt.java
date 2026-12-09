package com.pixelstudio.modelo.estrategia;

import java.awt.image.BufferedImage;

public interface EstrategiaPixelArt {
    String getNombre();
    BufferedImage convertir(BufferedImage imagen, int tamanoPixel);
}