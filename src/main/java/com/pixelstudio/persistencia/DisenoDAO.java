package com.pixelstudio.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

import com.pixelstudio.modelo.Diseno;
import com.pixelstudio.excepciones.DisenoException;

public class DisenoDAO {
    public DisenoDAO() throws DisenoException {
        asegurarColumnaProyecto();
    }

    private void asegurarColumnaProyecto() throws DisenoException {
        String sqlAgregar = "ALTER TABLE disenos ADD COLUMN proyecto_id INTEGER";
        try (Connection conexion = ConexionBD.conectar()) {
            boolean existeColumna = false;
            try (Statement sentencia = conexion.createStatement();
                 ResultSet resultado = sentencia.executeQuery(
                     "PRAGMA table_info(disenos)"
                 )) {
                while (resultado.next()) {
                    if ("proyecto_id".equals(resultado.getString("name"))) {
                        existeColumna = true;
                        break;
                    }
                }
            }
            if (!existeColumna) {
                try (Statement sentencia = conexion.createStatement()) {
                    sentencia.executeUpdate(sqlAgregar);
                }
            }
        } catch (SQLException e) {
            throw new DisenoException("No se pudo preparar la tabla de diseños.", e);
        }
    }

    public boolean guardar(int proyectoId, String nombre, String datos) throws DisenoException {
        if (proyectoId <= 0) {
            throw new DisenoException("El identificador del proyecto no es válido.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DisenoException("Debes ingresar un nombre para el diseño.");
        }
        if (datos == null || datos.trim().isEmpty()) {
            throw new DisenoException("No existen datos del dibujo para guardar.");
        }
        String sql =
            "INSERT INTO disenos (nombre, datos, proyecto_id) "
            + "SELECT ?, ?, id FROM proyectos WHERE id = ?";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql)) {
                sentencia.setString(1, nombre.trim());
                sentencia.setString(2, datos);
                sentencia.setInt(3, proyectoId);
                return sentencia.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new DisenoException("Error al guardar el diseño.", e);
        }
    }

    public List<Diseno> listarPorProyecto(int proyectoId) throws DisenoException {
        if (proyectoId <= 0) {
            throw new DisenoException("El identificador del proyecto no es válido.");
        }
        List<Diseno> disenos = new ArrayList<>();
        String sql =
            "SELECT id, proyecto_id, nombre, datos, fecha_creacion "
            + "FROM disenos WHERE proyecto_id = ? ORDER BY id DESC";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql)) {
                sentencia.setInt(1, proyectoId);
                try (ResultSet resultado = sentencia.executeQuery()) {
                    while (resultado.next()) {
                        Diseno diseno = new Diseno(
                            resultado.getInt("id"),
                            resultado.getInt("proyecto_id"),
                            resultado.getString("nombre"),
                            resultado.getString("datos"),
                            resultado.getString("fecha_creacion")
                        );
                        disenos.add(diseno);
                    }
                }
            }
            return disenos;
        } catch (SQLException e) {
            throw new DisenoException("Error al consultar los diseños del proyecto.",e);
        }
    }

    public Diseno buscarPorId(int disenoId) throws DisenoException {
        if (disenoId <= 0) {
            throw new DisenoException("El identificador del diseño no es válido.");
        }
        String sql =
            "SELECT id, proyecto_id, nombre, datos, fecha_creacion "
            + "FROM disenos WHERE id = ?";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql)) {
                sentencia.setInt(1, disenoId);
                try (ResultSet resultado = sentencia.executeQuery()) {
                    if (resultado.next()) {
                        return new Diseno(
                            resultado.getInt("id"),
                            resultado.getInt("proyecto_id"),
                            resultado.getString("nombre"),
                            resultado.getString("datos"),
                            resultado.getString("fecha_creacion")
                        );
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new DisenoException("Error al buscar el diseño.", e);
        }
    }

    public boolean eliminar(int disenoId) throws DisenoException {
        if (disenoId <= 0) {
            throw new DisenoException("El identificador del diseño no es válido.");
        }
        String sql =
            "DELETE FROM disenos WHERE id = ?";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql)) {
                sentencia.setInt(1, disenoId);
                return sentencia.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new DisenoException("Error al eliminar el diseño.", e);
        }
    }
}