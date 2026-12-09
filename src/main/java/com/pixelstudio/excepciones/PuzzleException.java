package com.pixelstudio.excepciones;

public class PuzzleException extends PixelStudioException {
    public PuzzleException(String mensaje) {
        super(mensaje);
    }

    public PuzzleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
