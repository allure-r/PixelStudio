package com.pixelstudio.controlador;

import java.util.List;

import com.pixelstudio.excepciones.PuzzleException;
import com.pixelstudio.modelo.GestorPuzzle;
import com.pixelstudio.modelo.PiezaPuzzle;
import com.pixelstudio.modelo.ResultadoPuzzle;
import com.pixelstudio.servicio.ServicioPuzzle;

public class ControladorPuzzle {
    private final GestorPuzzle gestorPuzzle;
    private final ServicioPuzzle servicioPuzzle;

    public ControladorPuzzle(GestorPuzzle gestorPuzzle, ServicioPuzzle servicioPuzzle) {
        if (gestorPuzzle == null || servicioPuzzle == null) { 
        	throw new IllegalArgumentException("El gestor y el servicio del rompecabezas no pueden ser nulos.");
        }
        this.gestorPuzzle = gestorPuzzle;
        this.servicioPuzzle = servicioPuzzle;
    }

    public void intercambiarPiezas(int indice1, int indice2) {
        int cantidad = gestorPuzzle.getCantidadPiezas();
        if (indice1 < 0 || indice2 < 0 || indice1 >= cantidad || indice2 >= cantidad) {
            throw new IndexOutOfBoundsException("Los índices de las piezas no son válidos.");
        }
        if (indice1 == indice2) {
            return;
        }
        intercambiarPosiciones(gestorPuzzle.getPiezas().get(indice1), gestorPuzzle.getPiezas().get(indice2));
    }

    public void intercambiarPosiciones(PiezaPuzzle pieza1, PiezaPuzzle pieza2) {
        if (pieza1 == null || pieza2 == null) {
            throw new IllegalArgumentException("Las piezas no pueden ser nulas.");
        }
        int fila1 = pieza1.getFilaActual();
        int columna1 = pieza1.getColumnaActual();
        pieza1.setPosicionActual(pieza2.getFilaActual(), pieza2.getColumnaActual());
        pieza2.setPosicionActual(fila1, columna1);
    }

    public boolean comprobarVictoria() {
        return gestorPuzzle.estaResuelto();
    }

    public void registrarVictoria(int movimientos, int segundos, String dificultad) throws PuzzleException {
        servicioPuzzle.registrarResultado(movimientos, segundos, dificultad);
    }

    public List<ResultadoPuzzle> mejoresResultados(int limite) throws PuzzleException {
        return servicioPuzzle.mejoresResultados(limite);
    }

    public GestorPuzzle getGestorPuzzle() {
        return gestorPuzzle;
    }
}