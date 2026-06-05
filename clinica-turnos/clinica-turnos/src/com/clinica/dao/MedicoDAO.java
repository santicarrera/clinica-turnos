package com.clinica.dao;

import com.clinica.modelo.Especialidad;
import com.clinica.modelo.Medico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC del DAO de médicos. Usa un JOIN con la tabla
 * especialidad para reconstruir el objeto Médico completo.
 */
public class MedicoDAO implements DAO<Medico> {

    private final Conexion conexion;

    public MedicoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    @Override
    public void guardar(Medico m) {
        String sql = "INSERT INTO medico (nombre, matricula, especialidad_id) VALUES (?, ?, ?)";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getMatricula());
            ps.setInt(3, m.getEspecialidad().getId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) m.setId(rs.getInt(1));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al guardar médico", ex);
        }
    }

    @Override
    public Medico buscarPorId(int id) {
        String sql = consultaBase() + " WHERE m.id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar médico", ex);
        }
        return null;
    }

    @Override
    public List<Medico> listar() {
        List<Medico> lista = new ArrayList<>();
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(consultaBase() + " ORDER BY m.nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            throw new RuntimeException("Error al listar médicos", ex);
        }
        return lista;
    }

    @Override
    public void actualizar(Medico m) {
        String sql = "UPDATE medico SET nombre = ?, matricula = ?, especialidad_id = ? WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getMatricula());
            ps.setInt(3, m.getEspecialidad().getId());
            ps.setInt(4, m.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar médico", ex);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM medico WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al eliminar médico", ex);
        }
    }

    private String consultaBase() {
        return "SELECT m.id, m.nombre, m.matricula, e.id AS esp_id, e.nombre AS esp_nombre "
                + "FROM medico m JOIN especialidad e ON m.especialidad_id = e.id";
    }

    private Medico mapear(ResultSet rs) throws SQLException {
        Especialidad esp = new Especialidad(rs.getInt("esp_id"), rs.getString("esp_nombre"));
        return new Medico(rs.getInt("id"), rs.getString("nombre"),
                rs.getString("matricula"), esp);
    }
}
