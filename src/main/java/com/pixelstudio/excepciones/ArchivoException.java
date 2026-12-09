package com.pixelstudio.excepciones;

public class ArchivoException extends PixelStudioException {
    public ArchivoException(String mensaje) {
        super(mensaje);
    }

    public ArchivoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
