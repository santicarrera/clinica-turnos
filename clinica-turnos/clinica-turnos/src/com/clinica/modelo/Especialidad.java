package com.clinica.modelo;

/**
 * Aca se aplica responsabilidad unica: esta clase SOLO representa los datos de una
 * especialidad. No se guarda en la base de datos ni muestra nada.
 */
public class Especialidad {
    private int id;
    private String nombre;

    public Especialidad(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }

    @Override
    public String toString() {
        return "[" + id + "] " + nombre;
    }
}
