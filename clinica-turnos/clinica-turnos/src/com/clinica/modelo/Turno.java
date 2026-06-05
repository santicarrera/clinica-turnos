package com.clinica.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** SRP: solo modela un turno (la reunion entre un paciente y un médico). */
public class Turno {
    private int id;
    private Paciente paciente;
    private Medico medico;
    private LocalDateTime fecha;
    private String estado; // PROGRAMADO / CANCELADO

    public Turno(int id, Paciente paciente, Medico medico, LocalDateTime fecha, String estado) {
        this.id = id;
        this.paciente = paciente;
        this.medico = medico;
        this.fecha = fecha;
        this.estado = estado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Paciente getPaciente() { return paciente; }
    public Medico getMedico() { return medico; }
    public LocalDateTime getFecha() { return fecha; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "[" + id + "] " + fecha.format(f) + " | " + estado
                + " | Paciente: " + paciente.getNombre()
                + " | Médico: " + medico.getNombre();
    }
}
