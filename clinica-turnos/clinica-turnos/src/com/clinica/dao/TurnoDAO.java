package com.clinica.dao;

import com.clinica.modelo.Especialidad;
import com.clinica.modelo.Medico;
import com.clinica.modelo.Paciente;
import com.clinica.modelo.Turno;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JOIN reconstruye el
 * turno junto con su paciente y su médico.

 */
public class TurnoDAO implements DAO<Turno> {

    private final Conexion conexion;

    public TurnoDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    @Override
    public void guardar(Turno t) {
        String sql = "INSERT INTO turno (paciente_id, medico_id, fecha, estado) VALUES (?, ?, ?, ?)";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, t.getPaciente().getId());
            ps.setInt(2, t.getMedico().getId());
            ps.setString(3, t.getFecha().toString());
            ps.setString(4, t.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) t.setId(rs.getInt(1));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al guardar turno", ex);
        }
    }

    @Override
    public Turno buscarPorId(int id) {
        String sql = consultaBase() + " WHERE t.id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar turno", ex);
        }
        return null;
    }

    @Override
    public List<Turno> listar() {
        List<Turno> lista = new ArrayList<>();
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(consultaBase() + " ORDER BY t.fecha");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException ex) {
            throw new RuntimeException("Error al listar turnos", ex);
        }
        return lista;
    }

    @Override
    public void actualizar(Turno t) {
        // Lo usamos sobre todo para cambiar el estado (cancelar el turno).
        String sql = "UPDATE turno SET paciente_id = ?, medico_id = ?, fecha = ?, estado = ? WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.getPaciente().getId());
            ps.setInt(2, t.getMedico().getId());
            ps.setString(3, t.getFecha().toString());
            ps.setString(4, t.getEstado());
            ps.setInt(5, t.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar turno", ex);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM turno WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al eliminar turno", ex);
        }
    }

    private String consultaBase() {
        return "SELECT t.id, t.fecha, t.estado, "
                + "p.id AS p_id, p.nombre AS p_nombre, p.dni AS p_dni, p.telefono AS p_tel, "
                + "m.id AS m_id, m.nombre AS m_nombre, m.matricula AS m_mat, "
                + "e.id AS e_id, e.nombre AS e_nombre "
                + "FROM turno t "
                + "JOIN paciente p ON t.paciente_id = p.id "
                + "JOIN medico m ON t.medico_id = m.id "
                + "JOIN especialidad e ON m.especialidad_id = e.id";
    }

    private Turno mapear(ResultSet rs) throws SQLException {
        Paciente p = new Paciente(rs.getInt("p_id"), rs.getString("p_nombre"),
                rs.getString("p_dni"), rs.getString("p_tel"));
        Especialidad e = new Especialidad(rs.getInt("e_id"), rs.getString("e_nombre"));
        Medico m = new Medico(rs.getInt("m_id"), rs.getString("m_nombre"),
                rs.getString("m_mat"), e);
        return new Turno(rs.getInt("id"), p, m,
                LocalDateTime.parse(rs.getString("fecha")), rs.getString("estado"));
    }
}