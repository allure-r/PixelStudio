package com.pixelstudio.modelo.herramienta;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;
import com.pixelstudio.modelo.comando.Comando;
import com.pixelstudio.modelo.comando.DibujarPixelComando;

public class HerramientaLapiz implements Herramienta {
    @Override
    public String getNombre() {
        return "Lápiz";
    }
    @Override
    public Comando crearComando(Lienzo lienzo, int fila, int columna, Color color) {
        if (!lienzo.esPosicionValida(fila, columna) || color.equals(lienzo.getColorPixel(fila, columna))) {
            return null;
        }
        return new DibujarPixelComando(lienzo, fila, columna, color);
    }
}