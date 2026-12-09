package com.pixelstudio.servicio;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import com.pixelstudio.excepciones.ArchivoException;

public class GestorImagenes {
    private BufferedImage imagenActual;
    
    public BufferedImage cargarImagen(File archivo) throws ArchivoException {
        if (archivo == null) {
            throw new ArchivoException("El archivo no puede ser nulo.");
        }
        try {
            BufferedImage imagen = ImageIO.read(archivo);
            if (imagen == null) {
                throw new ArchivoException("El archivo seleccionado no es una imagen compatible.");
            }
            imagenActual = imagen;
            return imagen;
        } catch (IOException e) {
            throw new ArchivoException("No se pudo cargar la imagen.", e);
        }
    }
    
    public void establecerImagen(BufferedImage imagen) {
        this.imagenActual = imagen;
    }

    public BufferedImage getImagenActual() {
        return imagenActual;
    }

    public boolean tieneImagen() {
        return imagenActual != null;
    }

    public void limpiarImagen() {
        imagenActual = null;
    }
}