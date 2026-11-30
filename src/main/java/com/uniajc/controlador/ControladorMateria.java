package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;

import com.uniajc.modelo.Materia;
import com.uniajc.servicios.MateriaService;

public class ControladorMateria {
    private final MateriaService servicio;

    public ControladorMateria() {
        this(new MateriaService());
    }

    public ControladorMateria(MateriaService servicio) {
        if (servicio == null) {
            throw new IllegalArgumentException("El servicio de materias es obligatorio.");
        }
        this.servicio = servicio;
    }

    public void registrar(Materia materia) {
        servicio.registrar(materia);
    }

    public List<Materia> obtenerTodos() {
        return servicio.obtenerTodos();
    }

    public Optional<Materia> buscarPorId(int id) {
        return servicio.buscarPorId(id);
    }

    public void actualizar(Materia materia) {
        servicio.actualizar(materia);
    }

    public void eliminar(int id) {
        servicio.eliminar(id);
    }
}
