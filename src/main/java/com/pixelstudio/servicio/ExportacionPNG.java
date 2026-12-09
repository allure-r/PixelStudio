package com.pixelstudio.servicio;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.function.IntConsumer;

import javax.imageio.ImageIO;

import com.pixelstudio.excepciones.ArchivoException;
import com.pixelstudio.modelo.Lienzo;

public class ExportacionPNG {
    private final Color[][] contenido;
    private final int escala;
    private final File destino;
    
    public ExportacionPNG(Color[][] contenido, int escala, File destino) throws ArchivoException {
        if (destino == null) {
            throw new ArchivoException("Debes elegir un archivo de destino.");
        }
        if (escala < 1 || escala > 64) {
            throw new ArchivoException("La escala debe estar entre 1 y 64.");
        }
        this.contenido = contenido;
        this.escala = escala;
        this.destino = destino;
    }

    public File ejecutar(IntConsumer progreso) throws ArchivoException {
        int filas = Lienzo.FILAS;
        int columnas = Lienzo.COLUMNAS;
        BufferedImage imagen = new BufferedImage(columnas * escala, filas * escala, BufferedImage.TYPE_INT_ARGB);
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                if (contenido[f][c] == null) {
                    continue;
                }
                int argb = contenido[f][c].getRGB() | 0xFF000000;
                for (int dy = 0; dy < escala; dy++) {
                    for (int dx = 0; dx < escala; dx++) {
                        imagen.setRGB(c * escala + dx, f * escala + dy, argb);
                    }
                }
            }
            progreso.accept((f + 1) * 90 / filas);
        }
        try {
            if (!ImageIO.write(imagen, "png", destino)) {
                throw new ArchivoException("No se pudo escribir el archivo PNG.");
            }
        } catch (IOException e) {
            throw new ArchivoException("No se pudo guardar la imagen: " + e.getMessage(), e);
        }
        progreso.accept(100);
        return destino;
    }
}