package com.pixelstudio.excepciones;

public class CamaraException extends PixelStudioException {
    public CamaraException(String mensaje) {
        super(mensaje);
    }

    public CamaraException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
