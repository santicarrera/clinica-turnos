package com.clinica.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * SRP (Responsabilidad Única): su única tarea es entregar una conexión a la
 * base de datos.
 */
public class Conexion {

    private static final String URL = "jdbc:sqlite:clinica.db";

    public Connection conectar() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo conectar a la base de datos", e);
        }
    }
}