package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InscripcionCursoDao {
    private static final String TABLA = "\"practica-mvc\".inscripciones";
    private static final String ESTUDIANTES = "\"practica-mvc\".estudiantes";
    private static final String GRUPOS = "\"practica-mvc\".grupos";
    private static final String MATERIAS = "\"practica-mvc\".materias";
    private static final String DOCENTES = "\"practica-mvc\".docentes";
    private static final String FROM = " FROM " + TABLA + " i "
            + "JOIN " + ESTUDIANTES + " e ON e.id = i.id_estudiante "
            + "JOIN " + GRUPOS + " g ON g.id = i.id_grupo "
            + "JOIN " + MATERIAS + " m ON m.id = g.id_materia "
            + "JOIN " + DOCENTES + " d ON d.id = g.id_docente";
    private static final String SELECT = "SELECT i.id, i.id_estudiante, i.id_grupo, i.final_grade, i.status, "
            + "e.name AS student_name, e.lastname AS student_lastname, e.email AS student_email, "
            + "m.id AS subject_id, m.name AS subject_name, m.credits AS subject_credits, "
            + "d.id AS teacher_id, d.name AS teacher_name, d.specialty AS teacher_specialty, "
            + "d.email AS teacher_email, g.classroom, g.schedule" + FROM;

    public void guardar(InscripcionCurso dato) {
        String sql = "INSERT INTO " + TABLA + " (id_estudiante, id_grupo, final_grade, status) VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement consulta = preparar(sql)) {
            asignar(consulta, dato);
            try (ResultSet fila = consulta.executeQuery()) {
                if (fila.next()) {
                    dato.setIdInscripcion(fila.getInt("id"));
                }
            }
        } catch (SQLException error) {
            throw errorDatos(error);
        }
    }

    public List<InscripcionCurso> obtenerTodos() {
        List<InscripcionCurso> resultados = new ArrayList<>();
        try (PreparedStatement consulta = preparar(SELECT + " ORDER BY i.id");
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                resultados.add(mapear(filas));
            }
        } catch (SQLException error) {
            throw errorDatos(error);
        }
        return resultados;
    }

    public Optional<InscripcionCurso> buscarPorId(int id) {
        try (PreparedStatement consulta = preparar(SELECT + " WHERE i.id = ?")) {
            consulta.setInt(1, id);
            try (ResultSet fila = consulta.executeQuery()) {
                return fila.next() ? Optional.of(mapear(fila)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw errorDatos(error);
        }
    }

    public void actualizar(InscripcionCurso dato) {
        String sql = "UPDATE " + TABLA + " SET id_estudiante = ?, id_grupo = ?, final_grade = ?, status = ? WHERE id = ?";
        try (PreparedStatement consulta = preparar(sql)) {
            asignar(consulta, dato);
            consulta.setInt(5, dato.getIdInscripcion());
            verificarCambio(consulta.executeUpdate());
        } catch (SQLException error) {
            throw errorDatos(error);
        }
    }

    public void eliminar(int id) {
        try (PreparedStatement consulta = preparar("DELETE FROM " + TABLA + " WHERE id = ?")) {
            consulta.setInt(1, id);
            verificarCambio(consulta.executeUpdate());
        } catch (SQLException error) {
            throw errorDatos(error);
        }
    }

    private PreparedStatement preparar(String sql) throws SQLException {
        Connection conexion = ConexionDatabase.getConnection();
        if (conexion == null || conexion.isClosed()) {
            throw new IllegalStateException("No hay una conexión activa a la base de datos.");
        }
        return conexion.prepareStatement(sql);
    }

    private void asignar(PreparedStatement consulta, InscripcionCurso dato) throws SQLException {
        consulta.setInt(1, dato.getEstudiante().getIdEstudiante());
        consulta.setInt(2, dato.getGrupo().getIdGrupo());
        consulta.setBigDecimal(3, dato.getNotaFinal());
        consulta.setString(4, dato.getEstado());
    }

    private InscripcionCurso mapear(ResultSet fila) throws SQLException {
        Estudiante estudiante = new Estudiante(fila.getInt("id_estudiante"),
                fila.getString("student_name"), fila.getString("student_lastname"),
                fila.getString("student_email"));
        Materia materia = new Materia(fila.getInt("subject_id"),
                fila.getString("subject_name"), fila.getInt("subject_credits"));
        Docente docente = new Docente(fila.getInt("teacher_id"),
                fila.getString("teacher_name"), fila.getString("teacher_specialty"),
                fila.getString("teacher_email"));
        Grupo grupo = new Grupo(fila.getInt("id_grupo"), materia, docente,
                fila.getString("classroom"), fila.getString("schedule"));
        return new InscripcionCurso(fila.getInt("id"), estudiante, grupo,
                fila.getBigDecimal("final_grade"), fila.getString("status"));
    }

    private void verificarCambio(int filas) {
        if (filas == 0) {
            throw new IllegalStateException("No se encontró el registro.");
        }
    }

    private IllegalStateException errorDatos(SQLException error) {
        String mensaje = switch (String.valueOf(error.getSQLState())) {
            case "23503" -> "La operación viola una relación con otro registro.";
            case "23505" -> "El estudiante ya está inscrito en ese grupo.";
            default -> "No se pudo completar la operación en la base de datos.";
        };
        return new IllegalStateException(mensaje, error);
    }
}
