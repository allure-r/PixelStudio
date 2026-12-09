package com.pixelstudio.modelo.herramienta;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;
import com.pixelstudio.modelo.comando.BorrarPixelComando;
import com.pixelstudio.modelo.comando.Comando;

public class HerramientaBorrador implements Herramienta {
    @Override
    public String getNombre() {
        return "Borrador";
    }
    @Override
    public Comando crearComando(Lienzo lienzo, int fila, int columna, Color color) {
        if (!lienzo.esPosicionValida(fila, columna) || lienzo.getColorPixel(fila, columna) == null) {
            return null;
        }
        return new BorrarPixelComando(lienzo, fila, columna);
    }
}