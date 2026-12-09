package com.pixelstudio.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {
    private ConexionBD() {
    }

    public static String rutaArchivo() {
        return System.getProperty("pixelstudio.db", "pixelstudio.db");
    }

    public static Connection conectar() throws SQLException {
        Connection conexion = DriverManager.getConnection("jdbc:sqlite:" + rutaArchivo());
        try (Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            conexion.close();
            throw e;
        }
        return conexion;
    }
}