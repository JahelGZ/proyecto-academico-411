package com.uniajc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.modelo.Docente;

public class DocenteDao {
    private static final String TABLA = "\"practica-mvc\".docentes";
    private static final String SELECCION = "SELECT id, name, specialty, email FROM " + TABLA;

    public void guardar(Docente docente) {
        String sql = "INSERT INTO " + TABLA
                + " (name, specialty, email) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement consulta = preparar(sql)) {
            asignarDatos(consulta, docente);
            try (ResultSet fila = consulta.executeQuery()) {
                if (!fila.next()) {
                    throw new IllegalStateException("No se genero el ID del docente.");
                }
                docente.setIdDocente(fila.getInt("id"));
            }
        } catch (SQLException error) {
            throw errorDatos("No se pudo registrar el docente.", error);
        }
    }

    public List<Docente> obtenerTodos() {
        List<Docente> docentes = new ArrayList<>();
        try (PreparedStatement consulta = preparar(SELECCION + " ORDER BY id");
             ResultSet filas = consulta.executeQuery()) {
            while (filas.next()) {
                docentes.add(mapear(filas));
            }
            return docentes;
        } catch (SQLException error) {
            throw errorDatos("No se pudieron listar los docentes.", error);
        }
    }

    public Optional<Docente> buscarPorId(int id) {
        try (PreparedStatement consulta = preparar(SELECCION + " WHERE id = ?")) {
            consulta.setInt(1, id);
            try (ResultSet fila = consulta.executeQuery()) {
                return fila.next() ? Optional.of(mapear(fila)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw errorDatos("No se pudo buscar el docente.", error);
        }
    }

    public void actualizar(Docente docente) {
        String sql = "UPDATE " + TABLA + " SET name = ?, specialty = ?, email = ? WHERE id = ?";
        try (PreparedStatement consulta = preparar(sql)) {
            asignarDatos(consulta, docente);
            consulta.setInt(4, docente.getIdDocente());
            verificarCambio(consulta.executeUpdate());
        } catch (SQLException error) {
            throw errorDatos("No se pudo actualizar el docente.", error);
        }
    }

    public void eliminar(int id) {
        try (PreparedStatement consulta = preparar("DELETE FROM " + TABLA + " WHERE id = ?")) {
            consulta.setInt(1, id);
            verificarCambio(consulta.executeUpdate());
        } catch (SQLException error) {
            throw errorDatos("No se pudo eliminar el docente.", error);
        }
    }

    private PreparedStatement preparar(String sql) throws SQLException {
        Connection conexion = ConexionDatabase.getConnection();
        if (conexion == null || conexion.isClosed()) {
            throw new IllegalStateException("No hay una conexión activa a la base de datos.");
        }
        return conexion.prepareStatement(sql);
    }

    private void asignarDatos(PreparedStatement consulta, Docente docente) throws SQLException {
        consulta.setString(1, docente.getNombre());
        consulta.setString(2, docente.getEspecialidad());
        consulta.setString(3, docente.getEmail());
    }

    private Docente mapear(ResultSet fila) throws SQLException {
        return new Docente(fila.getInt("id"), fila.getString("name"),
                fila.getString("specialty"), fila.getString("email"));
    }

    private void verificarCambio(int filas) {
        if (filas == 0) {
            throw new IllegalStateException("No se encontro el docente solicitado.");
        }
    }

    private IllegalStateException errorDatos(String mensaje, SQLException error) {
        String detalle = switch (String.valueOf(error.getSQLState())) {
            case "23503" -> "El docente esta relacionado con uno o mas grupos.";
            case "23505" -> "Ya existe un docente con ese correo electronico.";
            default -> mensaje;
        };
        return new IllegalStateException(detalle, error);
    }
}
