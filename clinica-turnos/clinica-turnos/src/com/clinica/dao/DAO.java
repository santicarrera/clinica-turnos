package com.clinica.dao;

import java.util.List;

/**
 * Interfaz genérica de acceso a datos (CRUD).
 *
 * Aca hay 3 principios SOLID:
 *
 * - DIP (Inversión de Dependencias): el servicio dependerá de esta
 *   ABSTRACCIÓN, no de las clases concretas (PacienteDAO, etc.).
 *
 * - ISP (Segregación de Interfaces): es una interfaz chiquita y específica,solamente tiene
 *   losmétodos básicos que todos los DAO necesitan.
 *
 * - OCP (Abierto/Cerrado): si necesitamos agregar una entidad nueva
 *   como "Receta", creamos un RecetaDAO que implemente esta interfaz.
 *   No hace falta modificar el codigo, se puede extender
 *
 * @param <T> tipo de entidad que maneja el DAO
 */
public interface DAO<T> {
    void guardar(T entidad);
    T buscarPorId(int id);
    List<T> listar();
    void actualizar(T entidad);
    void eliminar(int id);
}
