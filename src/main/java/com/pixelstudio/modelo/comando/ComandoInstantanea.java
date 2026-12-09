package com.pixelstudio.modelo.comando;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;

public abstract class ComandoInstantanea implements Comando {
    private final Lienzo lienzo;
    private final Color[][] anterior;
    private final Color[][] nuevo;

    protected ComandoInstantanea(Lienzo lienzo, Color[][] nuevo) {
        this.lienzo = lienzo;
        this.anterior = lienzo.copiarContenido();
        this.nuevo = nuevo;
    }

    @Override
    public void ejecutar() {
        lienzo.reemplazarContenido(nuevo);
    }

    @Override
    public void deshacer() {
        lienzo.reemplazarContenido(anterior);
    }
}