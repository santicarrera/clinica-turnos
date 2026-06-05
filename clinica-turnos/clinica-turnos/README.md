# Sistema de Gestión de Turnos Médicos

Trabajo práctico — backend en **Java puro** (sin frameworks) conectado a
**MySQL**, aplicando los **5 principios SOLID** y arquitectura en 3 capas.

## Estructura del proyecto (12 clases)

```
clinica-turnos/
├── database/
│   └── clinica.sql              # Script de creación de la base de datos
└── src/com/clinica/
    ├── modelo/                  # CAPA MODELO (solo datos)
    │   ├── Especialidad.java
    │   ├── Paciente.java
    │   ├── Medico.java
    │   └── Turno.java
    ├── dao/                     # CAPA DE ACCESO A DATOS
    │   ├── Conexion.java        # conexión a MySQL
    │   ├── DAO.java             # interfaz genérica (abstracción)
    │   ├── EspecialidadDAO.java
    │   ├── PacienteDAO.java
    │   ├── MedicoDAO.java
    │   └── TurnoDAO.java
    ├── servicio/                # CAPA DE NEGOCIO
    │   └── ClinicaService.java
    └── Main.java                # arma todo y muestra el ejemplo
```

## Cómo ejecutarlo (con SQLite — sin instalar ningún servidor)

La base de datos es un archivo `clinica.db` que **se crea solo** dentro del
proyecto la primera vez que ejecutás `Main`. No hace falta instalar MySQL ni
abrir ninguna herramienta.

1. Descargar el driver **SQLite JDBC** (`sqlite-jdbc-3.46.1.3.jar`) desde:
   https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.1.3/sqlite-jdbc-3.46.1.3.jar
2. Agregarlo al proyecto en IntelliJ:
   *File → Project Structure → Libraries → + → Java →* elegí el `.jar` →
   asignalo al módulo `clinica-turnos` → *Apply → OK*.
3. Ejecutar la clase `Main`. ¡Listo!

> Es posible que veas un aviso `SLF4J: No SLF4J providers were found`. Es
> inofensivo: el programa funciona igual, solo significa que el driver no
> encontró un sistema de logueo (no lo necesitamos).

> El archivo `database/clinica.sql` se incluye solo como documentación del
> modelo; con SQLite no necesitás ejecutarlo, las tablas se crean desde el código.

## Funcionalidades
- Registrar pacientes
- Registrar médicos
- Crear turnos (valida que no sea una fecha pasada)
- Cancelar turnos
- Listar turnos por paciente y por médico

---

## Cómo se aplican los 5 principios SOLID

### S — Single Responsibility (Responsabilidad Única)
Cada clase tiene una sola tarea:
- Las clases de `modelo` solo guardan datos.
- Las clases `...DAO` solo se ocupan de la base de datos.
- `Conexion` solo abre la conexión.
- `ClinicaService` solo tiene la lógica de negocio.

### O — Open/Closed (Abierto/Cerrado)
La interfaz `DAO<T>` deja el sistema **abierto a extensión y cerrado a
modificación**: si mañana hace falta una entidad nueva (por ejemplo
"Receta"), se crea un `RecetaDAO` que implemente `DAO<Receta>`. **No se
modifica** ninguna clase ya existente, solo se agrega una nueva.

### L — Liskov Substitution (Sustitución de Liskov)
`PacienteDAO`, `MedicoDAO`, `TurnoDAO` y `EspecialidadDAO` implementan la
misma interfaz `DAO<T>`, por lo que son **intercambiables**: donde se espera
un `DAO` se puede usar cualquiera de ellos sin que el programa se rompa.

### I — Interface Segregation (Segregación de Interfaces)
`DAO<T>` es una interfaz **pequeña y específica**, con solo los métodos que
todo DAO realmente necesita (guardar, buscar, listar, actualizar, eliminar).
No obligamos a las clases a implementar métodos que no usan.

### D — Dependency Inversion (Inversión de Dependencias)
`ClinicaService` **NO depende** de las clases concretas (`PacienteDAO`,
etc.), depende de la **abstracción** `DAO<T>`. Además, no crea sus
dependencias con `new`: las recibe por el **constructor** (inyección de
dependencias, que se hace en `Main`). Así podemos cambiar la implementación
del DAO sin tocar el servicio.

---

## Diagrama Entidad-Relación (texto)

```
  ESPECIALIDAD                       PACIENTE
  ┌──────────────┐                   ┌──────────────┐
  │ PK id        │                   │ PK id        │
  │    nombre    │                   │    nombre    │
  └──────┬───────┘                   │    dni (UQ)  │
         │ 1                         │    telefono  │
         │                           └──────┬───────┘
         │ tiene                            │ 1
         │ N                                │ solicita
  ┌──────┴───────┐                          │ N
  │   MEDICO     │                   ┌──────┴───────────┐
  │ PK id        │     atiende       │      TURNO       │
  │    nombre    │   1          N    │ PK id            │
  │    matricula │ ─────────────────>│ FK paciente_id   │
  │ FK espec._id │                   │ FK medico_id     │
  └──────────────┘                   │    fecha         │
                                     │    estado        │
                                     └──────────────────┘

  Relaciones (1 a N):
   - Una ESPECIALIDAD tiene muchos MÉDICOS.
   - Un PACIENTE tiene muchos TURNOS.
   - Un MÉDICO tiene muchos TURNOS.

  PK = clave primaria   FK = clave foránea   UQ = único
```

## Diagrama de flujo — Crear un turno

```
        Inicio
          │
          ▼
   Main crea Conexion, DAOs y Service
          │
          ▼
   servicio.crearTurno(pacienteId, medicoId, fecha)
          │
          ▼
   ¿Existen el paciente y el médico? ──No──► Error: "inexistente"
          │ Sí
          ▼
   ¿La fecha es futura? ──No──► Error: "fecha pasada"
          │ Sí
          ▼
   Crear Turno con estado = PROGRAMADO
          │
          ▼
   turnoDAO.guardar(turno)  ──►  INSERT en MySQL
          │
          ▼
   Mostrar "Turno creado"
          │
          ▼
         Fin
```

## Flujo general

```
Main  ─►  ClinicaService  ─►  DAO (interfaz)  ─►  DAO JDBC  ─►  MySQL
(arma)     (reglas)            (abstracción)       (SQL)
```