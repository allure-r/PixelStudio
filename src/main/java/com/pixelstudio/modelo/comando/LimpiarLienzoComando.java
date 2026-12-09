package com.pixelstudio.modelo.comando;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;

public class LimpiarLienzoComando extends ComandoInstantanea {
    public LimpiarLienzoComando(Lienzo lienzo) {
        super(lienzo, new Color[Lienzo.FILAS][Lienzo.COLUMNAS]);
    }

    @Override
    public String descripcion() {
        return "Limpiar lienzo";
    }
}
