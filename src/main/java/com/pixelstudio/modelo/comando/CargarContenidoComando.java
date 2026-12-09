package com.pixelstudio.modelo.comando;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;

public class CargarContenidoComando extends ComandoInstantanea {
    private final String origen;

    public CargarContenidoComando(Lienzo lienzo, Color[][] contenido, String origen) {
        super(lienzo, contenido);
        this.origen = origen;
    }

    @Override
    public String descripcion() {
        return "Cargar " + origen;
    }
}