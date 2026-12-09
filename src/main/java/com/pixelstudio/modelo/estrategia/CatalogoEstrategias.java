package com.pixelstudio.modelo.estrategia;

import java.util.List;

public final class CatalogoEstrategias {
    private CatalogoEstrategias() {
    }

    public static List<EstrategiaPixelArt> todas() {
        return List.of(new EstrategiaPixelado(), new EstrategiaEscalaGrises(), new EstrategiaColoresReducidos());
    }

    public static EstrategiaPixelArt porDefecto() {
        return todas().get(0);
    }
}