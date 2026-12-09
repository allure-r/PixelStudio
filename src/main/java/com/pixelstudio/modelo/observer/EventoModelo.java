package com.pixelstudio.modelo.observer;

public class EventoModelo {
    public enum Tipo {
        PIXEL_MODIFICADO,   
        LIENZO_REEMPLAZADO,
        HISTORIAL_MODIFICADO,
        HERRAMIENTA_CAMBIADA,
        COLOR_CAMBIADO
    }
    private final Tipo tipo;
    private final String mensaje;
    
    public EventoModelo(Tipo tipo, String mensaje) {
        this.tipo = tipo;
        this.mensaje = mensaje == null ? "" : mensaje;
    }
    
    public Tipo getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }
    @Override
    public String toString() {
        return tipo + (mensaje.isEmpty() ? "" : " - " + mensaje);
    }
}