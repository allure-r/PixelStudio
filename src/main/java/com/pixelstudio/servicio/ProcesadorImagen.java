package com.pixelstudio.servicio;

import java.awt.image.BufferedImage;

import com.pixelstudio.modelo.estrategia.EstrategiaPixelArt;

public class ProcesadorImagen {
    private EstrategiaPixelArt estrategia;

    public ProcesadorImagen(EstrategiaPixelArt estrategiaInicial) {
        setEstrategia(estrategiaInicial);
    }

    public void setEstrategia(EstrategiaPixelArt estrategia) {
        if (estrategia == null) {
            throw new IllegalArgumentException("La estrategia no puede ser nula.");
        }
        this.estrategia = estrategia;
    }

    public EstrategiaPixelArt getEstrategia() {
        return estrategia;
    }

    public BufferedImage procesar(BufferedImage imagen, int tamanoPixel) {
        if (imagen == null) {
            throw new IllegalArgumentException("La imagen no puede ser nula.");
        }
        return estrategia.convertir(imagen, tamanoPixel);
    }
}