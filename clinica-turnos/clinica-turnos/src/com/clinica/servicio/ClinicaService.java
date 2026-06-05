package com.clinica.servicio;

import com.clinica.dao.DAO;
import com.clinica.modelo.Especialidad;
import com.clinica.modelo.Medico;
import com.clinica.modelo.Paciente;
import com.clinica.modelo.Turno;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de servicio: contiene la LÓGICA DE NEGOCIO (validaciones y reglas).
 *
 * Acá se ven dos principios SOLID muy claramente:
 *
 * - DIP (Inversión de Dependencias): esta clase depende de la interfaz
 *   DAO<...> (una ABSTRACCIÓN), NO de las clases concretas PacienteDAO,
 *   MedicoDAO, etc. Además NO crea sus dependencias con "new": las recibe
 *   por el CONSTRUCTOR (inyección de dependencias). Por eso podríamos
 *   cambiar la implementación del DAO sin tocar este servicio.
 *
 * - SRP (Responsabilidad Única): su única tarea es coordinar los casos de
 *   uso de la clínica. No abre conexiones (eso es del DAO) ni guarda datos
 *   (eso es del modelo).
 */
public class ClinicaService {

    private final DAO<Paciente> pacienteDAO;
    private final DAO<Medico> medicoDAO;
    private final DAO<Especialidad> especialidadDAO;
    private final DAO<Turno> turnoDAO;

    // Inyección de dependencias por constructor (DIP).
    public ClinicaService(DAO<Paciente> pacienteDAO, DAO<Medico> medicoDAO,DAO<Especialidad> especialidadDAO,DAO<Turno> turnoDAO) {
        this.pacienteDAO = pacienteDAO;
        this.medicoDAO = medicoDAO;
        this.especialidadDAO = especialidadDAO;
        this.turnoDAO = turnoDAO;
    }

    // ---------- Registrar paciente ----------
    public Paciente registrarPaciente(String nombre, String dni, String telefono) {
        if (nombre == null || nombre.isBlank() || dni == null || dni.isBlank()) {
            throw new IllegalArgumentException("Nombre y DNI son obligatorios.");
        }
        Paciente p = new Paciente(0, nombre, dni, telefono);
        pacienteDAO.guardar(p);
        return p;
    }

    // ---------- Registrar médico ----------
    public Medico registrarMedico(String nombre, String matricula, int especialidadId) {
        Especialidad esp = especialidadDAO.buscarPorId(especialidadId);
        if (esp == null) {
            throw new IllegalArgumentException("La especialidad no existe.");
        }
        Medico m = new Medico(0, nombre, matricula, esp);
        medicoDAO.guardar(m);
        return m;
    }

    // ---------- Crear turno ----------
    public Turno crearTurno(int pacienteId, int medicoId, LocalDateTime fecha) {
        Paciente paciente = pacienteDAO.buscarPorId(pacienteId);
        Medico medico = medicoDAO.buscarPorId(medicoId);
        if (paciente == null || medico == null) {
            throw new IllegalArgumentException("Paciente o médico inexistente.");
        }
        // Regla de negocio: no se permiten turnos en el pasado.
        if (fecha.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se puede crear un turno en una fecha pasada.");
        }
        Turno turno = new Turno(0, paciente, medico, fecha, "PROGRAMADO");
        turnoDAO.guardar(turno);
        return turno;
    }

    // ---------- Cancelar turno ----------
    public Turno cancelarTurno(int turnoId) {
        Turno turno = turnoDAO.buscarPorId(turnoId);
        if (turno == null) {
            throw new IllegalArgumentException("El turno no existe.");
        }
        if (turno.getEstado().equals("CANCELADO")) {
            throw new IllegalArgumentException("El turno ya estaba cancelado.");
        }
        turno.setEstado("CANCELADO");
        turnoDAO.actualizar(turno);
        return turno;
    }

    // ---------- Listar turnos por paciente ----------
    public List<Turno> listarTurnosPorPaciente(int pacienteId) {
        List<Turno> resultado = new ArrayList<>();
        for (Turno t : turnoDAO.listar()) {
            if (t.getPaciente().getId() == pacienteId) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    // ---------- Listar turnos por médico ----------
    public List<Turno> listarTurnosPorMedico(int medicoId) {
        List<Turno> resultado = new ArrayList<>();
        for (Turno t : turnoDAO.listar()) {
            if (t.getMedico().getId() == medicoId) {
                resultado.add(t);
            }
        }
        return resultado;
    }

    // Métodos auxiliares para mostrar catálogos. Podria cambiarse con otra clase especifica para listar pero igual esta bien
    public List<Especialidad> listarEspecialidades() { return especialidadDAO.listar(); }
    public List<Paciente> listarPacientes() { return pacienteDAO.listar(); }
    public List<Medico> listarMedicos() { return medicoDAO.listar(); }
}
