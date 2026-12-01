package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.uniajc.dao.MateriaDao;
import com.uniajc.modelo.Materia;

class MateriaServiceTest {
    @Test
    void aceptaLimitesDeCreditos() {
        RegistroMateriaDao dao = new RegistroMateriaDao();
        MateriaService servicio = new MateriaService(dao);

        servicio.registrar(new Materia(0, "Introducción", 1));
        servicio.registrar(new Materia(0, "Proyecto", 10));

        assertEquals(2, dao.registrosGuardados);
    }

    @Test
    void rechazaCreditosFueraDelRango() {
        RegistroMateriaDao dao = new RegistroMateriaDao();
        MateriaService servicio = new MateriaService(dao);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Materia(0, "Materia", 0)));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Materia(0, "Materia", 11)));
        assertEquals(0, dao.registrosGuardados);
    }

    @Test
    void rechazaNombreVacio() {
        MateriaService servicio = new MateriaService(new RegistroMateriaDao());

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Materia(0, " ", 3)));
    }

    @Test
    void rechazaBuscarPorIdNoPositivo() {
        MateriaService servicio = new MateriaService(new RegistroMateriaDao());

        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorId(0));
        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> servicio.buscarPorId(-1)).getMessage().contains("ID"));
    }

    private static class RegistroMateriaDao extends MateriaDao {
        private int registrosGuardados;

        @Override
        public void guardar(Materia materia) {
            registrosGuardados++;
        }
    }
}
