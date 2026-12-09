package com.pixelstudio.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pixelstudio.excepciones.PuzzleException;
import com.pixelstudio.modelo.ResultadoPuzzle;

public class ResultadoPuzzleDAO {
    public void guardar(int movimientos, int tiempoSegundos, String dificultad) throws PuzzleException {
        String sql = "INSERT INTO resultados_puzzle "
            + "(movimientos, tiempo_segundos, dificultad) VALUES (?, ?, ?)";
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, movimientos);
            sentencia.setInt(2, tiempoSegundos);
            sentencia.setString(3, dificultad);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw new PuzzleException("No se pudo guardar el resultado del rompecabezas.", e);
        }
    }

    public List<ResultadoPuzzle> listarMejores(int limite) throws PuzzleException {
        String sql = "SELECT id, movimientos, tiempo_segundos, dificultad, fecha_completado "
            + "FROM resultados_puzzle ORDER BY tiempo_segundos ASC, movimientos ASC LIMIT ?";
        List<ResultadoPuzzle> lista = new ArrayList<>();
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, limite);
            try (ResultSet rs = sentencia.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ResultadoPuzzle(
                        rs.getInt("id"),
                        rs.getInt("movimientos"),
                        rs.getInt("tiempo_segundos"),
                        rs.getString("dificultad"),
                        rs.getString("fecha_completado")
                    ));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PuzzleException("No se pudieron consultar los resultados.", e);
        }
    }
}