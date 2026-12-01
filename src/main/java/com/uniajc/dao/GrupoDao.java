package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.modelo.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GrupoDao {
    private static final String TABLA = "\"practica-mvc\".grupos";
    private static final String MATERIAS = "\"practica-mvc\".materias";
    private static final String DOCENTES = "\"practica-mvc\".docentes";
    private static final String SELECT = "SELECT g.id, g.id_materia, m.name AS materia_name, m.credits, "
            + "g.id_docente, d.name AS docente_name, d.specialty, d.email, g.classroom, g.schedule "
            + "FROM " + TABLA + " g "
            + "JOIN " + MATERIAS + " m ON m.id = g.id_materia "
            + "JOIN " + DOCENTES + " d ON d.id = g.id_docente";

    public void guardar(Grupo dato) {
        String sql = "INSERT INTO " + TABLA + " (id_materia, id_docente, classroom, schedule) VALUES (?, ?, ?, ?) RETURNING id";
        try (PreparedStatement consulta = preparar(sql)) {
            asignar(consulta, dato);
            try (ResultSet fila = consulta.executeQuery()) {
                if (fila.next()) {
                    dato.setIdGrupo(fila.getInt("id"));
                }
            }
        } catch (SQLException error) {
            throw errorDatos(error);
        }
    }

    public List<Grupo> obtenerTodos() {
        List<Grupo> resultados = new ArrayList<>();
        try (PreparedStatement consulta = preparar(SELECT + " ORDER BY g.id");
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                resultados.add(mapear(filas));
            }
        } catch (SQLException error) {
            throw errorDatos(error);
        }
        return resultados;
    }

    public Optional<Grupo> buscarPorId(int id) {
        try (PreparedStatement consulta = preparar(SELECT + " WHERE g.id = ?")) {
            consulta.setInt(1, id);
            try (ResultSet fila = consulta.executeQuery()) {
                return fila.next() ? Optional.of(mapear(fila)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw errorDatos(error);
        }
    }

    public void actualizar(Grupo dato) {
        String sql = "UPDATE " + TABLA + " SET id_materia = ?, id_docente = ?, classroom = ?, schedule = ? WHERE id = ?";
        try (PreparedStatement consulta = preparar(sql)) {
            asignar(consulta, dato);
            consulta.setInt(5, dato.getIdGrupo());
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

    private void asignar(PreparedStatement consulta, Grupo dato) throws SQLException {
        consulta.setInt(1, dato.getMateria().getIdMateria());
        consulta.setInt(2, dato.getDocente().getIdDocente());
        consulta.setString(3, dato.getAula());
        consulta.setString(4, dato.getHorario());
    }

    private Grupo mapear(ResultSet fila) throws SQLException {
        Materia materia = new Materia(fila.getInt("id_materia"),
                fila.getString("materia_name"), fila.getInt("credits"));
        Docente docente = new Docente(fila.getInt("id_docente"),
                fila.getString("docente_name"), fila.getString("specialty"), fila.getString("email"));
        return new Grupo(fila.getInt("id"), materia, docente,
                fila.getString("classroom"), fila.getString("schedule"));
    }

    private void verificarCambio(int filas) {
        if (filas == 0) {
            throw new IllegalStateException("No se encontró el registro.");
        }
    }

    private IllegalStateException errorDatos(SQLException error) {
        String mensaje = switch (String.valueOf(error.getSQLState())) {
            case "23503" -> "La operación viola una relación con otro registro.";
            default -> "No se pudo completar la operación en la base de datos.";
        };
        return new IllegalStateException(mensaje, error);
    }
}
