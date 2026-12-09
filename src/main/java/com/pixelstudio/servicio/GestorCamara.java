package com.pixelstudio.servicio;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import com.github.sarxos.webcam.Webcam;

import com.pixelstudio.excepciones.CamaraException;

public class GestorCamara {
    private Webcam camara;
    private volatile boolean camaraActiva;

    public GestorCamara() {
        camara = null;
        camaraActiva = false;
    }

    public List<String> obtenerCamarasDisponibles() throws CamaraException {
        try {
            List<String> nombres = new ArrayList<>();
            List<Webcam> camaras = Webcam.getWebcams();
            for (Webcam dispositivo : camaras) {
                nombres.add(dispositivo.getName());
            }
            return nombres;
        } catch (Exception e) {
            throw new CamaraException("No se pudieron obtener las cámaras disponibles.", e);
        }
    }
    
    public synchronized void iniciarCamara() throws CamaraException {
        if (camaraActiva) {
            return;
        }
        try {
            camara = Webcam.getDefault();
            if (camara == null) {
                throw new CamaraException("No se encontró ninguna cámara web disponible.");
            }
            boolean abierta = camara.open();
            if (!abierta) {
                camara = null;
                throw new CamaraException("No se pudo iniciar la cámara web.");
            }
            camaraActiva = true;
        } catch (CamaraException e) {
            throw e;
        } catch (Exception e) {
            camara = null;
            camaraActiva = false;
            throw new CamaraException("Ocurrió un error al iniciar la cámara.", e);
        }
    }
    
    public synchronized BufferedImage capturarImagen() throws CamaraException {
        if (!camaraActiva || camara == null) {
            throw new CamaraException("Primero debes iniciar la cámara.");
        }
        try {
            BufferedImage imagen = camara.getImage();
            if (imagen == null) {
                throw new CamaraException("No se pudo capturar la imagen.");
            }
            return imagen;
        } catch (CamaraException e) {
            throw e;
        } catch (Exception e) {
            throw new CamaraException("Ocurrió un error al capturar la imagen.", e);
        }
    }
    
    public synchronized void cerrarCamara() {
        if (camara != null && camara.isOpen()) {
            camara.close();
        }
        camara = null;
        camaraActiva = false;
    }
    
    public boolean estaActiva() {
        return camaraActiva;
    }
}