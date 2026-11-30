package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InscripcionCursoDao {
    private static final String TABLA = "\"practica-mvc\".inscripciones";
    private static final String SELECT = "SELECT id, id_estudiante, id_grupo, final_grade, status FROM " + TABLA;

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
        try (PreparedStatement consulta = preparar(SELECT + " ORDER BY id");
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
        try (PreparedStatement consulta = preparar(SELECT + " WHERE id = ?")) {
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
        return new InscripcionCurso(fila.getInt("id"), new Estudiante(fila.getInt("id_estudiante"), null, null, null), new Grupo(fila.getInt("id_grupo"), null, null, null, null), fila.getBigDecimal("final_grade"), fila.getString("status"));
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
