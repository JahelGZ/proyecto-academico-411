package com.uniajc.controlador;

import java.util.List;
import java.util.Optional;

import com.uniajc.modelo.Estudiante;
import com.uniajc.servicios.EstudianteService;

public class ControladorEstudiante {
    private final EstudianteService estudianteService;

    public ControladorEstudiante() {
        this(new EstudianteService());
    }

    public ControladorEstudiante(EstudianteService estudianteService) {
        if (estudianteService == null) {
            throw new IllegalArgumentException("El servicio de estudiantes es obligatorio.");
        }
        this.estudianteService = estudianteService;
    }

    public void registrarEstudiante(Estudiante estudiante) {
        estudianteService.registrarEstudiante(estudiante);
    }

    public List<Estudiante> obtenerTodos() {
        return estudianteService.obtenerTodos();
    }

    public Optional<Estudiante> buscarPorId(int id) {
        return estudianteService.buscarPorId(id);
    }

    public void actualizarEstudiante(Estudiante estudiante) {
        estudianteService.actualizarEstudiante(estudiante);
    }

    public void eliminarEstudiante(int id) {
        estudianteService.eliminarEstudiante(id);
    }
}
