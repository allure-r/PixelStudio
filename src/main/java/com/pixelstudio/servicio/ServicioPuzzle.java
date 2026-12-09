package com.pixelstudio.servicio;

import java.util.List;

import com.pixelstudio.excepciones.PuzzleException;
import com.pixelstudio.modelo.ResultadoPuzzle;
import com.pixelstudio.persistencia.ResultadoPuzzleDAO;
import com.pixelstudio.util.ValidadorDatos;

public class ServicioPuzzle {
    private final ResultadoPuzzleDAO dao = new ResultadoPuzzleDAO();

    public void registrarResultado(int movimientos, int segundos, String dificultad) throws PuzzleException {
        if (movimientos < 0 || segundos < 0 || !ValidadorDatos.esTextoValido(dificultad)) {
            throw new PuzzleException("Los datos del resultado no son válidos.");
        }
        dao.guardar(movimientos, segundos, dificultad.trim());
    }
    
    public List<ResultadoPuzzle> mejoresResultados(int limite) throws PuzzleException {
        if (limite < 1) {
            throw new PuzzleException("El límite debe ser mayor que cero.");
        }
        return dao.listarMejores(limite);
    }
}