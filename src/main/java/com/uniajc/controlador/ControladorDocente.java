package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;

import com.uniajc.modelo.Docente;
import com.uniajc.servicios.DocenteService;

public class ControladorDocente {
    private final DocenteService servicio;

    public ControladorDocente() {
        this(new DocenteService());
    }

    public ControladorDocente(DocenteService servicio) {
        if (servicio == null) {
            throw new IllegalArgumentException("El servicio de docentes es obligatorio.");
        }
        this.servicio = servicio;
    }

    public void registrar(Docente docente) {
        servicio.registrar(docente);
    }

    public List<Docente> obtenerTodos() {
        return servicio.obtenerTodos();
    }

    public Optional<Docente> buscarPorId(int id) {
        return servicio.buscarPorId(id);
    }

    public void actualizar(Docente docente) {
        servicio.actualizar(docente);
    }

    public void eliminar(int id) {
        servicio.eliminar(id);
    }
}
