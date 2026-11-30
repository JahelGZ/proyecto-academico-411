package com.uniajc.controlador;

import com.uniajc.modelo.InscripcionCurso;
import com.uniajc.servicios.InscripcionCursoService;
import java.util.List;
import java.util.Optional;

public class ControladorInscripcionCurso {
    private final InscripcionCursoService servicio;

    public ControladorInscripcionCurso(InscripcionCursoService servicio) {
        this.servicio = servicio;
    }

    public void registrar(InscripcionCurso dato) {
        servicio.registrar(dato);
    }

    public List<InscripcionCurso> obtenerTodos() {
        return servicio.obtenerTodos();
    }

    public Optional<InscripcionCurso> buscarPorId(int id) {
        return servicio.buscarPorId(id);
    }

    public void actualizar(InscripcionCurso dato) {
        servicio.actualizar(dato);
    }

    public void eliminar(int id) {
        servicio.eliminar(id);
    }
}
