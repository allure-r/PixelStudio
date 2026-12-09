package com.pixelstudio.modelo.herramienta;

import java.awt.Color;

import com.pixelstudio.modelo.Lienzo;
import com.pixelstudio.modelo.comando.Comando;
import com.pixelstudio.modelo.comando.RellenarComando;

public class HerramientaRelleno implements Herramienta {
    @Override
    public String getNombre() {
        return "Relleno";
    }
    @Override
    public Comando crearComando(Lienzo lienzo, int fila, int columna, Color color) {
        Color[][] resultado = RellenarComando.calcular(lienzo, fila, columna, color);
        return resultado == null ? null : new RellenarComando(lienzo, fila, columna, resultado);
    }
    @Override
    public boolean admiteArrastre() {
        return false;
    }
}