package com.pixelstudio.modelo;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import com.pixelstudio.excepciones.ArchivoException;
import com.pixelstudio.excepciones.DisenoException;
import com.pixelstudio.modelo.observer.EventoModelo;
import com.pixelstudio.modelo.observer.GestorNotificaciones;
import com.pixelstudio.modelo.observer.Observador;
import com.pixelstudio.modelo.observer.SujetoObservable;

public class Lienzo implements SujetoObservable {
    public static final int FILAS = 24;
    public static final int COLUMNAS = 24;
    private Color[][] pixeles;
    private final GestorNotificaciones notificador;

    public Lienzo() {
        pixeles = new Color[FILAS][COLUMNAS];
        notificador = new GestorNotificaciones();
    }

    public int getFilas() {
        return FILAS;
    }

    public int getColumnas() {
        return COLUMNAS;
    }

    public boolean esPosicionValida(int fila, int columna) {
        return fila >= 0 && fila < FILAS && columna >= 0 && columna < COLUMNAS;
    }

    public Color getColorPixel(int fila, int columna) {
        return esPosicionValida(fila, columna) ? pixeles[fila][columna] : null;
    }

    public Color[][] copiarContenido() {
        Color[][] copia = new Color[FILAS][COLUMNAS];
        for (int f = 0; f < FILAS; f++) {
            System.arraycopy(pixeles[f], 0, copia[f], 0, COLUMNAS);
        }
        return copia;
    }

    public int contarPixelesUsados() {
        int total = 0;
        for (Color[] fila : pixeles) {
            for (Color color : fila) {
                if (color != null) {
                    total++;
                }
            }
        }
        return total;
    }

    public Map<Integer, Integer> histograma() {
        Map<Integer, Integer> conteo = new HashMap<>();
        for (Color[] fila : pixeles) {
            for (Color color : fila) {
                if (color != null) {
                    conteo.merge(color.getRGB() & 0xFFFFFF, 1, Integer::sum);
                }
            }
        }
        return conteo;
    }

    public void establecerPixel(int fila, int columna, Color color) {
        if (!esPosicionValida(fila, columna)) {
            return;
        }
        Color anterior = pixeles[fila][columna];
        boolean iguales = anterior == null ? color == null : anterior.equals(color);
        if (iguales) {
            return;
        }
        pixeles[fila][columna] = color;
        notificarObservadores(new EventoModelo(EventoModelo.Tipo.PIXEL_MODIFICADO, ""));
    }

    public void reemplazarContenido(Color[][] nuevo) {
        if (nuevo == null || nuevo.length != FILAS) {
            throw new IllegalArgumentException("El contenido no tiene la cantidad correcta de filas.");
        }
        Color[][] copia = new Color[FILAS][COLUMNAS];
        for (int f = 0; f < FILAS; f++) {
            if (nuevo[f] == null || nuevo[f].length != COLUMNAS) {
                throw new IllegalArgumentException("La fila " + (f + 1) + " no tiene la cantidad correcta de columnas.");
            }
            System.arraycopy(nuevo[f], 0, copia[f], 0, COLUMNAS);
        }
        pixeles = copia;
        notificarObservadores(new EventoModelo(EventoModelo.Tipo.LIENZO_REEMPLAZADO, ""));
    }

    public void limpiar() {
        reemplazarContenido(new Color[FILAS][COLUMNAS]);
    }

    public String exportarTexto() {
        StringBuilder datos = new StringBuilder();
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                Color color = pixeles[f][c];
                datos.append(color == null ? "-" : String.format("%06X", color.getRGB() & 0xFFFFFF));
                if (c < COLUMNAS - 1) {
                    datos.append(',');
                }
            }
            if (f < FILAS - 1) {
                datos.append(';');
            }
        }
        return datos.toString();
    }

    public static Color[][] matrizDesdeTexto(String datos) throws DisenoException {
        if (datos == null || datos.trim().isEmpty()) {
            throw new DisenoException("Los datos del dibujo están vacíos.");
        }
        String[] filas = datos.split(";", -1);
        if (filas.length != FILAS) {
            throw new DisenoException("El dibujo no tiene la cantidad correcta de filas.");
        }
        Color[][] matriz = new Color[FILAS][COLUMNAS];
        for (int f = 0; f < FILAS; f++) {
            String[] columnas = filas[f].split(",", -1);
            if (columnas.length != COLUMNAS) {
                throw new DisenoException("La fila " + (f + 1) + " no contiene la cantidad correcta de píxeles.");
            }
            for (int c = 0; c < COLUMNAS; c++) {
                String valor = columnas[c].trim();
                if (valor.equals("-")) {
                    matriz[f][c] = null;
                } else if (valor.matches("[0-9A-Fa-f]{6}")) {
                    matriz[f][c] = new Color(Integer.parseInt(valor, 16));
                } else {
                    throw new DisenoException("Se encontró un color inválido en la fila " + (f + 1) + ".");
                }
            }
        }
        return matriz;
    }

    public static Color[][] matrizDesdeImagen(BufferedImage imagen) throws ArchivoException {
        if (imagen == null) {
            throw new ArchivoException("La imagen no puede ser nula.");
        }
        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();
        
        if (ancho <= 0 || alto <= 0) {
            throw new ArchivoException("La imagen no tiene dimensiones válidas.");
        }

        Color[][] matriz = new Color[FILAS][COLUMNAS];

        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                int x = Math.min((int) ((c + 0.5) * ancho / COLUMNAS), ancho - 1);
                int y = Math.min((int) ((f + 0.5) * alto / FILAS), alto - 1);
                Color color = new Color(imagen.getRGB(x, y), true);

                matriz[f][c] = color.getAlpha() == 0
                    ? null
                    : new Color(color.getRed(), color.getGreen(), color.getBlue());
            }
        }
        return matriz;
    }

    public BufferedImage aImagen(int escala, Color fondo) {
        return aImagen(pixeles, escala, fondo);
    }

    public static BufferedImage aImagen(Color[][] matriz, int escala, Color fondo) {
        BufferedImage imagen = new BufferedImage(
            COLUMNAS * escala, FILAS * escala, BufferedImage.TYPE_INT_ARGB
        );
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                Color color = matriz[f][c] != null ? matriz[f][c] : fondo;
                if (color == null) {
                    continue;
                }
                int argb = color.getRGB() | 0xFF000000;
                for (int dy = 0; dy < escala; dy++) {
                    for (int dx = 0; dx < escala; dx++) {
                        imagen.setRGB(c * escala + dx, f * escala + dy, argb);
                    }
                }
            }
        }
        return imagen;
    }

    @Override
    public void agregarObservador(Observador observador) {
        notificador.agregarObservador(observador);
    }

    @Override
    public void eliminarObservador(Observador observador) {
        notificador.eliminarObservador(observador);
    }

    @Override
    public void notificarObservadores(EventoModelo evento) {
        notificador.notificarObservadores(evento);
    }

    public int cantidadObservadores() {
        return notificador.cantidadObservadores();
    }
}