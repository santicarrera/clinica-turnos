package com.clinica;

import com.clinica.dao.*;
import com.clinica.modelo.Especialidad;
import com.clinica.modelo.Medico;
import com.clinica.modelo.Paciente;
import com.clinica.modelo.Turno;
import com.clinica.servicio.ClinicaService;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

/**
 * El main Arma el sistema (inyeccion de dependencias manual) y
 * muestra un ejemplo de uso.
 * El metodo inicializarBaseDeDatos() crea las tablas la primera vez, así que
 * no hace falta ninguna herramienta externa: solo ejecutar esta clase.
 */
public class Main {

    public static void main(String[] args) {

        //Una sola fuente de conexión
        Conexion conexion = new Conexion();

        //Crea las tablas y los datos iniciales si no existen
        inicializarBaseDeDatos(conexion);

        //Creamos los DAO, para implementar la interfaz DAO
        DAO<Especialidad> especialidadDAO = new EspecialidadDAO(conexion);
        DAO<Paciente> pacienteDAO = new PacienteDAO(conexion);
        DAO<Medico> medicoDAO = new MedicoDAO(conexion);
        DAO<Turno> turnoDAO = new TurnoDAO(conexion);

        //Inyectamos los DAO en el servicio (DIP)
        ClinicaService servicio = new ClinicaService(pacienteDAO, medicoDAO, especialidadDAO, turnoDAO);

        //Ejemplo de uso
        System.out.println("=== ESPECIALIDADES DISPONIBLES ===");
        for (Especialidad e : servicio.listarEspecialidades()) {
            System.out.println(e);
        }

        System.out.println("\n=== REGISTRAR PACIENTE Y MÉDICO ===");
        Paciente paciente = servicio.registrarPaciente("Juan Pérez", "30111222", "2614000000");
        System.out.println("Paciente registrado: " + paciente);

        int idEspecialidad = servicio.listarEspecialidades().get(0).getId();
        Medico medico = servicio.registrarMedico("Dra. Ana Gómez", "MP-1001", idEspecialidad);
        System.out.println("Médico registrado: " + medico);

        System.out.println("\n=== CREAR TURNO ===");
        Turno turno = servicio.crearTurno(
                paciente.getId(), medico.getId(),
                LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0));
        System.out.println("Turno creado: " + turno);

        System.out.println("\n=== TURNOS DEL PACIENTE " + paciente.getId() + " ===");
        servicio.listarTurnosPorPaciente(paciente.getId()).forEach(System.out::println);

        System.out.println("\n=== CANCELAR TURNO ===");
        Turno cancelado = servicio.cancelarTurno(turno.getId());
        System.out.println("Estado actual: " + cancelado.getEstado());

        System.out.println("\n=== TURNOS DEL MÉDICO " + medico.getId() + " ===");
        servicio.listarTurnosPorMedico(medico.getId()).forEach(System.out::println);
    }

    /**
     * Crea las tablas si no existen y carga las especialidades iniciales.
     * También limpia los datos de ejemplo (turnos, médicos y pacientes) para
     * que el ejemplo se pueda volver a ejecutar sin errores de datos repetidos.
     */
    private static void inicializarBaseDeDatos(Conexion conexion) {
        String[] tablas = {
                "CREATE TABLE IF NOT EXISTS especialidad (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nombre TEXT NOT NULL)",
                "CREATE TABLE IF NOT EXISTS paciente (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nombre TEXT NOT NULL, " +
                        "dni TEXT NOT NULL UNIQUE, " +
                        "telefono TEXT)",
                "CREATE TABLE IF NOT EXISTS medico (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nombre TEXT NOT NULL, " +
                        "matricula TEXT NOT NULL UNIQUE, " +
                        "especialidad_id INTEGER NOT NULL, " +
                        "FOREIGN KEY (especialidad_id) REFERENCES especialidad(id))",
                "CREATE TABLE IF NOT EXISTS turno (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "paciente_id INTEGER NOT NULL, " +
                        "medico_id INTEGER NOT NULL, " +
                        "fecha TEXT NOT NULL, " +
                        "estado TEXT NOT NULL DEFAULT 'PROGRAMADO', " +
                        "FOREIGN KEY (paciente_id) REFERENCES paciente(id), " +
                        "FOREIGN KEY (medico_id) REFERENCES medico(id))"
        };

        try (Connection con = conexion.conectar();
             Statement st = con.createStatement()) {

            for (String sql : tablas) {
                st.execute(sql);
            }

            // Limpia datos de ejemplo (respetando el orden por las claves foráneas).
            st.execute("DELETE FROM turno");
            st.execute("DELETE FROM medico");
            st.execute("DELETE FROM paciente");

            // Carga las especialidades solo si la tabla está vacía.
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM especialidad")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    st.execute("INSERT INTO especialidad (nombre) VALUES "
                            + "('Cardiología'), ('Pediatría'), ('Clínica Médica')");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al inicializar la base de datos", e);
        }
    }
}
