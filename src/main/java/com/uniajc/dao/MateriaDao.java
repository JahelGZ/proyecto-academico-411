package com.uniajc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.modelo.Materia;

public class MateriaDao {
    private static final String TABLA = "\"practica-mvc\".materias";
    private static final String SELECCION = "SELECT id, name, credits FROM " + TABLA;

    public void guardar(Materia materia) {
        String sql = "INSERT INTO " + TABLA + " (name, credits) VALUES (?, ?) RETURNING id";
        try (PreparedStatement consulta = preparar(sql)) {
            asignarDatos(consulta, materia);
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next()) {
                    throw new IllegalStateException("No se genero el ID de la materia.");
                }
                materia.setIdMateria(fila.getInt("id"));
            }
        } catch (SQLException error) {
            throw errorDatos("No se pudo registrar la materia.", error);
        }
    }

    public List<Materia> obtenerTodos() {
        List<Materia> materias = new ArrayList<>();
        try (PreparedStatement consulta = preparar(SELECCION + " ORDER BY id");
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                materias.add(mapear(filas));
            }
            return materias;
        } catch (SQLException error) {
            throw errorDatos("No se pudieron listar las materias.", error);
        }
    }

    public Optional<Materia> buscarPorId(int id) {
        try (PreparedStatement consulta = preparar(SELECCION + " WHERE id = ?")) {
            consulta.setInt(1, id);
            try (ResultSet fila = consulta.executeQuery()) {
                return fila.next() ? Optional.of(mapear(fila)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw errorDatos("No se pudo buscar la materia.", error);
        }
    }

    public void actualizar(Materia materia) {
        String sql = "UPDATE " + TABLA + " SET name = ?, credits = ? WHERE id = ?";
        try (PreparedStatement consulta = preparar(sql)) {
            asignarDatos(consulta, materia);
            consulta.setInt(3, materia.getIdMateria());
            verificarCambio(consulta.executeUpdate());
        } catch (SQLException error) {
            throw errorDatos("No se pudo actualizar la materia.", error);
        }
    }

    public void eliminar(int id) {
        try (PreparedStatement consulta = preparar("DELETE FROM " + TABLA + " WHERE id = ?")) {
            consulta.setInt(1, id);
            verificarCambio(consulta.executeUpdate());
        } catch (SQLException error) {
            throw errorDatos("No se pudo eliminar la materia.", error);
        }
    }

    private PreparedStatement preparar(String sql) throws SQLException {
        Connection conexion = ConexionDatabase.getConnection();
        if (conexion == null || conexion.isClosed()) {
            throw new IllegalStateException("No hay una conexión activa a la base de datos.");
        }
        return conexion.prepareStatement(sql);
    }

    private void asignarDatos(PreparedStatement consulta, Materia materia) throws SQLException {
        consulta.setString(1, materia.getNombreMateria());
        consulta.setInt(2, materia.getCreditos());
    }

    private Materia mapear(ResultSet fila) throws SQLException {
        return new Materia(fila.getInt("id"), fila.getString("name"), fila.getInt("credits"));
    }

    private void verificarCambio(int filas) {
        if (filas == 0) {
            throw new IllegalStateException("No se encontro la materia solicitada.");
        }
    }

    private IllegalStateException errorDatos(String mensaje, SQLException error) {
        String detalle = switch (String.valueOf(error.getSQLState())) {
            case "23503" -> "La materia esta relacionada con uno o mas grupos.";
            default -> mensaje;
        };
        return new IllegalStateException(detalle, error);
    }
}
