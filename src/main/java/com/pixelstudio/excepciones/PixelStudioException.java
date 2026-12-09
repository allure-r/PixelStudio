package com.pixelstudio.excepciones;

public class PixelStudioException extends Exception {
    public PixelStudioException(String mensaje) {
        super(mensaje);
    }

    public PixelStudioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
