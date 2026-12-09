package com.pixelstudio.modelo.herramienta;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;
import com.pixelstudio.modelo.comando.Comando;

public interface Herramienta {
    String getNombre();
    Comando crearComando(Lienzo lienzo, int fila, int columna, Color color);
    default boolean admiteArrastre() {
        return true;
    }
}