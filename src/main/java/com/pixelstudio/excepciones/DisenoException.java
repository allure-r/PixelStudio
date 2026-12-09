package com.pixelstudio.excepciones;

public class DisenoException extends PixelStudioException {
    public DisenoException(String mensaje) {
        super(mensaje);
    }

    public DisenoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
