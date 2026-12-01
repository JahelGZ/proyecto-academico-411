package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.uniajc.dao.EstudianteDao;
import com.uniajc.modelo.Estudiante;

class EstudianteServiceTest {
    @Test
    void registraEstudianteValido() {
        RegistroEstudianteDao dao = new RegistroEstudianteDao();
        Estudiante estudiante = new Estudiante(0, "Ana", "Pérez", "ana@uniajc.edu.co");

        new EstudianteService(dao).registrarEstudiante(estudiante);

        assertSame(estudiante, dao.guardado);
    }

    @Test
    void rechazaEstudianteNulo() {
        RegistroEstudianteDao dao = new RegistroEstudianteDao();

        assertThrows(IllegalArgumentException.class,
                () -> new EstudianteService(dao).registrarEstudiante(null));
        assertNull(dao.guardado);
    }

    @Test
    void rechazaNombreApellidoYCorreoInvalidos() {
        EstudianteService servicio = new EstudianteService(new RegistroEstudianteDao());

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(
                        new Estudiante(0, " ", "Pérez", "ana@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(
                        new Estudiante(0, "Ana", "", "ana@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarEstudiante(
                        new Estudiante(0, "Ana", "Pérez", "correo-invalido")));
    }

    @Test
    void rechazaBuscarPorIdNoPositivo() {
        EstudianteService servicio = new EstudianteService(new RegistroEstudianteDao());

        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorId(0));
        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorId(-1));
    }

    private static class RegistroEstudianteDao extends EstudianteDao {
        private Estudiante guardado;

        @Override
        public void guardar(Estudiante estudiante) {
            guardado = estudiante;
        }
    }
}
