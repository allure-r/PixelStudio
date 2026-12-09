package com.pixelstudio.excepciones;

public class ProyectoException extends PixelStudioException {
    public ProyectoException(String mensaje) {
        super(mensaje);
    }

    public ProyectoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
