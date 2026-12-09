package com.pixelstudio.persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBD {
    private InicializadorBD() {
    }
    
    public static void inicializar() {
        String sqlProyectos =
            "CREATE TABLE IF NOT EXISTS proyectos (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "nombre TEXT NOT NULL, " +
            "descripcion TEXT, " +
            "fecha_creacion TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP" +
            ")";
        String sqlDisenos =
            "CREATE TABLE IF NOT EXISTS disenos (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "nombre TEXT NOT NULL, " +
            "datos TEXT NOT NULL, " +
            "fecha_creacion TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "proyecto_id INTEGER, " +
            "FOREIGN KEY (proyecto_id) REFERENCES proyectos(id)" +
            ")";
        String sqlResultados =
            "CREATE TABLE IF NOT EXISTS resultados_puzzle (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "movimientos INTEGER NOT NULL, " +
            "tiempo_segundos INTEGER NOT NULL, " +
            "dificultad TEXT NOT NULL, " +
            "fecha_completado TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP" +
            ")";
        try (Connection conexion = ConexionBD.conectar();
             Statement sentencia = conexion.createStatement()) {
            sentencia.execute(sqlProyectos);
            sentencia.execute(sqlDisenos);
            sentencia.execute(sqlResultados);
            precargarProyectos(conexion);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo inicializar la base de datos (" + ConexionBD.rutaArchivo() + "): " + e.getMessage(), e);
        }
    }

    private static final String[] PRECARGADOS = {"foto1", "foto2", "foto3", "foto4"};

    private static void precargarProyectos(Connection conexion) throws SQLException {
        int version;
        try (Statement st = conexion.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            version = rs.next() ? rs.getInt(1) : 0;
        }
        if (version >= 1) {
            return;
        }
        boolean autoCommit = conexion.getAutoCommit();
        conexion.setAutoCommit(false);
        try {
            for (int i = PRECARGADOS.length - 1; i >= 0; i--) {
                String nombre = PRECARGADOS[i];
                String datos = leerRecurso("/precargados/" + nombre + ".txt");
                if (datos == null || existeProyecto(conexion, nombre)) {
                    continue;
                }
                long proyectoId;
                try (PreparedStatement ps = conexion.prepareStatement(
                        "INSERT INTO proyectos (nombre, descripcion) VALUES (?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.setString(2, "Imagen precargada en pixel art (24x24)");
                    ps.executeUpdate();
                    try (ResultSet claves = ps.getGeneratedKeys()) {
                        claves.next();
                        proyectoId = claves.getLong(1);
                    }
                }
                try (PreparedStatement ps = conexion.prepareStatement(
                        "INSERT INTO disenos (nombre, datos, proyecto_id) VALUES (?, ?, ?)")) {
                    ps.setString(1, nombre);
                    ps.setString(2, datos);
                    ps.setLong(3, proyectoId);
                    ps.executeUpdate();
                }
            }
            try (Statement st = conexion.createStatement()) {
                st.execute("PRAGMA user_version = 1");
            }
            conexion.commit();
        } catch (SQLException e) {
            conexion.rollback();
            throw e;
        } finally {
            conexion.setAutoCommit(autoCommit);
        }
    }

    private static boolean existeProyecto(Connection conexion, String nombre) throws SQLException {
        try (PreparedStatement ps = conexion.prepareStatement("SELECT 1 FROM proyectos WHERE nombre = ?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String leerRecurso(String ruta) {
        try (InputStream in = InicializadorBD.class.getResourceAsStream(ruta)) {
            return in == null ? null : new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            return null;
        }
    }
}
