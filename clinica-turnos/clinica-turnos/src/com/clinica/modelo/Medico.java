package com.clinica.modelo;

/** SRP: solo modela los datos de un médico y su especialidad. */
public class Medico {
    private int id;
    private String nombre;
    private String matricula;
    private Especialidad especialidad;

    public Medico(int id, String nombre, String matricula, Especialidad especialidad) {
        this.id = id;
        this.nombre = nombre;
        this.matricula = matricula;
        this.especialidad = especialidad;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public String getMatricula() { return matricula; }
    public Especialidad getEspecialidad() { return especialidad; }

    @Override
    public String toString() {
        return "[" + id + "] " + nombre + " - " + especialidad.getNombre()
                + " (Mat. " + matricula + ")";
    }
}
