# Sistema Académico UNIAJC

Aplicación de escritorio desarrollada como proyecto académico para organizar la información de estudiantes, docentes y materias. El sistema permite crear grupos de clase, inscribir estudiantes y registrar sus calificaciones en una base de datos PostgreSQL alojada en Neon.

## Integrantes

- Jahel Alejandro Gutierrez Enriquez
- Alejandro Mosquera Corrales

## Qué permite hacer

| Módulo | Función |
| --- | --- |
| Estudiantes | Registrar y consultar los datos personales y de contacto de los estudiantes. |
| Docentes | Administrar los datos de los docentes, su especialidad y su correo. |
| Materias | Gestionar las materias y su número de créditos. |
| Grupos | Asociar una materia con un docente y definir el aula y el horario. |
| Inscripciones | Vincular un estudiante con un grupo, registrar su nota final y consultar el estado de la inscripción. |

El recorrido comienza con el registro de una materia y un docente. Con ambos se crea un grupo, al que después se inscribe un estudiante. La nota final puede quedar pendiente hasta que se registre una calificación.

## Diagrama del ecosistema académico

```mermaid
classDiagram
    class Estudiante {
        +int id_estudiante
        +string nombre
        +string apellido
        +string email
    }

    class Docente {
        +int id_docente
        +string nombre
        +string especialidad
    }

    class Materia {
        +int id_materia
        +string nombre_materia
        +int creditos
    }

    class Grupo {
        +int id_grupo
        +int id_materia
        +int id_docente
        +string aula
        +string horario
    }

    class Inscripcion_Curso {
        +int id_inscripcion
        +int id_estudiante
        +int id_grupo
        +float nota_final
        +string estado
    }

    Estudiante "1" -- "*" Inscripcion_Curso : se inscribe
    Grupo "1" -- "*" Inscripcion_Curso : contiene alumnos
    Materia "1" -- "*" Grupo : se dicta en
    Docente "1" -- "*" Grupo : imparte
```

## Cómo está construido

El proyecto usa Java 17, Maven y PostgreSQL. Cuenta con vistas de escritorio en Swing y vistas de consola. Sigue una arquitectura MVC con capas de servicio y DAO. Las vistas reciben los datos del usuario, los controladores coordinan las operaciones, los servicios aplican las validaciones y los DAO acceden a PostgreSQL mediante JDBC.

Para configurar la conexión, coloca `config.properties` en la raíz del proyecto con las propiedades `URL`, `USERNAME` y `PASSWORD` de tu entorno. El archivo está excluido de Git.

Consulta la [guía de implementación](GUIA-IMPLEMENTACION.md) para ver el esquema de la base de datos y las convenciones del proyecto.
