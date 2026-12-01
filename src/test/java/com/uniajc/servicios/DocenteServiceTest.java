package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.uniajc.dao.DocenteDao;
import com.uniajc.modelo.Docente;

class DocenteServiceTest {
    @Test
    void registraDocenteValido() {
        RegistroDocenteDao dao = new RegistroDocenteDao();
        Docente docente = new Docente(0, "Ana Pérez", "Matemáticas", "ana@uniajc.edu.co");

        new DocenteService(dao).registrar(docente);

        assertSame(docente, dao.guardado);
    }

    @Test
    void rechazaDocenteNulo() {
        RegistroDocenteDao dao = new RegistroDocenteDao();

        assertThrows(IllegalArgumentException.class, () -> new DocenteService(dao).registrar(null));
        assertNull(dao.guardado);
    }

    @Test
    void rechazaNombreEspecialidadYCorreoInvalidos() {
        DocenteService servicio = new DocenteService(new RegistroDocenteDao());

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Docente(0, " ", "Matemáticas", "ana@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Docente(0, "Ana", "", "ana@uniajc.edu.co")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Docente(0, "Ana", "Matemáticas", "correo-invalido")));
    }

    @Test
    void rechazaBuscarPorIdNoPositivo() {
        DocenteService servicio = new DocenteService(new RegistroDocenteDao());

        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorId(0));
        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorId(-1));
    }

    private static class RegistroDocenteDao extends DocenteDao {
        private Docente guardado;

        @Override
        public void guardar(Docente docente) {
            guardado = docente;
        }
    }
}
