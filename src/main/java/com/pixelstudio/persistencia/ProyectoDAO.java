
package com.pixelstudio.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import com.pixelstudio.modelo.Proyecto;
import com.pixelstudio.excepciones.ProyectoException;

public class ProyectoDAO {
	
    public boolean guardar(Proyecto proyecto) throws ProyectoException {
        if (proyecto == null || proyecto.getNombre() == null || proyecto.getNombre().trim().isEmpty()) {
            throw new ProyectoException("El proyecto debe tener un nombre.");
        }
        String sql =
            "INSERT INTO proyectos (nombre, descripcion) VALUES (?, ?)";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql)) {
                sentencia.setString(1, proyecto.getNombre().trim());
                sentencia.setString(2, proyecto.getDescripcion());
                return sentencia.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new ProyectoException("Error al guardar el proyecto.", e);
        }
    }

    public List<Proyecto> listar() throws ProyectoException {
        List<Proyecto> proyectos = new ArrayList<>();
        String sql =
            "SELECT id, nombre, descripcion, fecha_creacion " +
            "FROM proyectos ORDER BY id DESC";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql);
                 ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Proyecto proyecto = new Proyecto(resultado.getInt("id"), resultado.getString("nombre"), resultado.getString("descripcion"), resultado.getString("fecha_creacion"));
                    proyectos.add(proyecto);
                }
            }
            return proyectos;
        } catch (SQLException e) {
            throw new ProyectoException("Error al consultar los proyectos.", e);
        }
    }

    public Proyecto buscarPorId(int id) throws ProyectoException {
        if (id <= 0) {
            throw new ProyectoException("El identificador del proyecto no es válido.");
        }
        String sql =
            "SELECT id, nombre, descripcion, fecha_creacion " +
            "FROM proyectos WHERE id = ?";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql)) {
                sentencia.setInt(1, id);
                try (ResultSet resultado =
                        sentencia.executeQuery()) {
                    if (resultado.next()) {
                        return new Proyecto(resultado.getInt("id"), resultado.getString("nombre"), resultado.getString("descripcion"), resultado.getString("fecha_creacion"));
                    }
                }
            }
            return null;
        } catch (SQLException e) {
            throw new ProyectoException("Error al buscar el proyecto.", e);
        }
    }

    public boolean eliminar(int id) throws ProyectoException {
        if (id <= 0) {
            throw new ProyectoException("El identificador del proyecto no es válido.");
        }
        String sqlDisenos =
            "DELETE FROM disenos WHERE proyecto_id = ?";
        String sqlProyecto =
            "DELETE FROM proyectos WHERE id = ?";
        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);
            try (
                PreparedStatement sentenciaDisenos =
                    conexion.prepareStatement(sqlDisenos);

                PreparedStatement sentenciaProyecto =
                    conexion.prepareStatement(sqlProyecto)
            ) {
                sentenciaDisenos.setInt(1, id);
                sentenciaDisenos.executeUpdate();

                sentenciaProyecto.setInt(1, id);
                int filas = sentenciaProyecto.executeUpdate();
                if (filas > 0) {
                    conexion.commit();
                    return true;
                } else {
                    conexion.rollback();
                    return false;
                }
            } catch (SQLException e) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new ProyectoException("Error al eliminar el proyecto y sus diseños asociados.", e);
        }
    }

    public boolean actualizar(Proyecto proyecto) throws ProyectoException {
        if (proyecto == null || proyecto.getId() <= 0 || proyecto.getNombre() == null || proyecto.getNombre().trim().isEmpty()) {
            throw new ProyectoException("Los datos del proyecto no son válidos.");
        }
        String sql =
            "UPDATE proyectos SET nombre = ?, descripcion = ? " +
            "WHERE id = ?";
        try (Connection conexion = ConexionBD.conectar()) {
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql)) {
                sentencia.setString(1, proyecto.getNombre().trim());
                sentencia.setString(2, proyecto.getDescripcion());
                sentencia.setInt(3,proyecto.getId());
                return sentencia.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new ProyectoException("Error al actualizar el proyecto.", e);
        }
    }
}