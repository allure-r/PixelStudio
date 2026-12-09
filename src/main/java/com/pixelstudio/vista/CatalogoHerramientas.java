package com.pixelstudio.vista;

import java.util.List;

import com.pixelstudio.modelo.herramienta.Herramienta;
import com.pixelstudio.modelo.herramienta.HerramientaBorrador;
import com.pixelstudio.modelo.herramienta.HerramientaLapiz;
import com.pixelstudio.modelo.herramienta.HerramientaRelleno;

public final class CatalogoHerramientas {
    private CatalogoHerramientas() {
    }

    public static List<Herramienta> todas() {
        return List.of(new HerramientaLapiz(), new HerramientaBorrador(), new HerramientaRelleno());
    }
}