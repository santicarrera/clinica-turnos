package com.clinica.dao;

import com.clinica.modelo.Especialidad;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * LSP (Sustitución de Liskov): implementa DAO<Especialidad>, así que es
 * intercambiable con cualquier otro DAO sin romper el programa.
 *
 * SRP: solo traduce entre objetos Especialidad y la tabla "especialidad".
 */
public class EspecialidadDAO implements DAO<Especialidad> {

    private final Conexion conexion;

    public EspecialidadDAO(Conexion conexion) {
        this.conexion = conexion;
    }

    @Override
    public void guardar(Especialidad e) {
        String sql = "INSERT INTO especialidad (nombre) VALUES (?)";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al guardar especialidad", ex);
        }
    }

    @Override
    public Especialidad buscarPorId(int id) {
        String sql = "SELECT * FROM especialidad WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Especialidad(rs.getInt("id"), rs.getString("nombre"));
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al buscar especialidad", ex);
        }
        return null;
    }

    @Override
    public List<Especialidad> listar() {
        List<Especialidad> lista = new ArrayList<>();
        String sql = "SELECT * FROM especialidad ORDER BY nombre";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Especialidad(rs.getInt("id"), rs.getString("nombre")));
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al listar especialidades", ex);
        }
        return lista;
    }

    @Override
    public void actualizar(Especialidad e) {
        String sql = "UPDATE especialidad SET nombre = ? WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setInt(2, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al actualizar especialidad", ex);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM especialidad WHERE id = ?";
        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Error al eliminar especialidad", ex);
        }
    }
}
