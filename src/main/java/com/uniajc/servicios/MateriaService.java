package com.uniajc.servicios;

import java.util.List;
import java.util.Optional;

import com.uniajc.dao.MateriaDao;
import com.uniajc.modelo.Materia;

public class MateriaService {
    private final MateriaDao materiaDao;

    public MateriaService() {
        this(new MateriaDao());
    }

    public MateriaService(MateriaDao materiaDao) {
        if (materiaDao == null) {
            throw new IllegalArgumentException("El DAO de materias es obligatorio.");
        }
        this.materiaDao = materiaDao;
    }

    public void registrar(Materia materia) {
        validar(materia);
        materiaDao.guardar(materia);
    }

    public List<Materia> obtenerTodos() {
        return materiaDao.obtenerTodos();
    }

    public Optional<Materia> buscarPorId(int id) {
        validarId(id);
        return materiaDao.buscarPorId(id);
    }

    public void actualizar(Materia materia) {
        validar(materia);
        validarId(materia.getIdMateria());
        materiaDao.actualizar(materia);
    }

    public void eliminar(int id) {
        validarId(id);
        materiaDao.eliminar(id);
    }

    private void validar(Materia materia) {
        if (materia == null) {
            throw new IllegalArgumentException("La materia es obligatoria.");
        }
        if (materia.getNombreMateria() == null || materia.getNombreMateria().isBlank()
                || materia.getNombreMateria().length() > 100) {
            throw new IllegalArgumentException("El nombre debe tener entre 1 y 100 caracteres.");
        }
        if (materia.getCreditos() < 1 || materia.getCreditos() > 10) {
            throw new IllegalArgumentException("Los creditos deben estar entre 1 y 10.");
        }
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID de la materia debe ser mayor que cero.");
        }
    }
}
