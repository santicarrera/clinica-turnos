package com.clinica.dao;

import com.clinica.modelo.Paciente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Implementación JDBC del DAO de pacientes (LSP + SRP). */
public class PacienteDAO implements DAO<Paciente> {

    private final Conexion conexion;

    public PacienteDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    @Override
    public void guardar(Paciente p) {
        String sql = "INSERT INTO paciente (nombre, dni, telefono) VALUES (?, ?, ?)";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDni());
            ps.setString(3, p.getTelefono());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getInt(1));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al guardar paciente", ex);
        }
    }

    @Override
    public Paciente buscarPorId(int id) {
        String sql = "SELECT * FROM paciente WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar paciente", ex);
        }
        return null;
    }

    @Override
    public List<Paciente> listar() {
        List<Paciente> lista = new ArrayList<>();
        String sql = "SELECT * FROM paciente ORDER BY nombre";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            throw new RuntimeException("Error al listar pacientes", ex);
        }
        return lista;
    }

    @Override
    public void actualizar(Paciente p) {
        String sql = "UPDATE paciente SET nombre = ?, dni = ?, telefono = ? WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getDni());
            ps.setString(3, p.getTelefono());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar paciente", ex);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM paciente WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al eliminar paciente", ex);
        }
    }

    private Paciente mapear(ResultSet rs) throws SQLException {
        return new Paciente(rs.getInt("id"), rs.getString("nombre"),
                rs.getString("dni"), rs.getString("telefono"));
    }
}
