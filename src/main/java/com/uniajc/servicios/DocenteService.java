package com.uniajc.servicios;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import com.uniajc.dao.DocenteDao;
import com.uniajc.modelo.Docente;

public class DocenteService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final DocenteDao docenteDao;

    public DocenteService() {
        this(new DocenteDao());
    }

    public DocenteService(DocenteDao docenteDao) {
        if (docenteDao == null) {
            throw new IllegalArgumentException("El DAO de docentes es obligatorio.");
        }
        this.docenteDao = docenteDao;
    }

    public void registrar(Docente docente) {
        validar(docente);
        docenteDao.guardar(docente);
    }

    public List<Docente> obtenerTodos() {
        return docenteDao.obtenerTodos();
    }

    public Optional<Docente> buscarPorId(int id) {
        validarId(id);
        return docenteDao.buscarPorId(id);
    }

    public void actualizar(Docente docente) {
        validar(docente);
        validarId(docente.getIdDocente());
        docenteDao.actualizar(docente);
    }

    public void eliminar(int id) {
        validarId(id);
        docenteDao.eliminar(id);
    }

    private void validar(Docente docente) {
        if (docente == null) {
            throw new IllegalArgumentException("El docente es obligatorio.");
        }
        validarTexto(docente.getNombre(), "nombre");
        validarTexto(docente.getEspecialidad(), "especialidad");
        if (docente.getEmail() == null || docente.getEmail().length() > 100
                || !EMAIL_PATTERN.matcher(docente.getEmail()).matches()) {
            throw new IllegalArgumentException("Ingrese un correo electronico valido.");
        }
    }

    private void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank() || valor.length() > 100) {
            throw new IllegalArgumentException("El campo " + campo + " debe tener entre 1 y 100 caracteres.");
        }
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID del docente debe ser mayor que cero.");
        }
    }
}
