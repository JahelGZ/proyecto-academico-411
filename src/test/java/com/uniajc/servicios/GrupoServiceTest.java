package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.uniajc.dao.GrupoDao;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Materia;

class GrupoServiceTest {
    @Test
    void registraGrupoConRelacionesYCamposValidos() {
        RegistroGrupoDao dao = new RegistroGrupoDao();
        Grupo grupo = grupoValido();

        new GrupoService(dao).registrar(grupo);

        assertEquals(1, dao.registrosGuardados);
    }

    @Test
    void rechazaRelacionesAusentesOConIdInvalido() {
        GrupoService servicio = new GrupoService(new RegistroGrupoDao());

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Grupo(0, null, docente(), "A101", "Lunes 9:00")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Grupo(0, materia(), null, "A101", "Lunes 9:00")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Grupo(0, new Materia(0, "Calculo", 3),
                        docente(), "A101", "Lunes 9:00")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new Grupo(0, materia(),
                        new Docente(0, "Ana", "Matematicas"), "A101", "Lunes 9:00")));
    }

    @Test
    void rechazaAulaYHorarioVaciosOQueSuperanLimites() {
        GrupoService servicio = new GrupoService(new RegistroGrupoDao());
        List<Grupo> invalidos = List.of(
                new Grupo(0, materia(), docente(), " ", "Lunes 9:00"),
                new Grupo(0, materia(), docente(), "A".repeat(51), "Lunes 9:00"),
                new Grupo(0, materia(), docente(), "A101", ""),
                new Grupo(0, materia(), docente(), "A101", "H".repeat(101)));

        for (Grupo grupo : invalidos) {
            assertThrows(IllegalArgumentException.class, () -> servicio.registrar(grupo));
        }
    }

    @Test
    void rechazaBuscarPorIdNoPositivo() {
        GrupoService servicio = new GrupoService(new RegistroGrupoDao());

        assertTrue(assertThrows(IllegalArgumentException.class,
                () -> servicio.buscarPorId(0)).getMessage().contains("ID"));
    }

    private static Grupo grupoValido() {
        return new Grupo(0, materia(), docente(), "A101", "Lunes 9:00");
    }

    private static Materia materia() {
        return new Materia(1, "Calculo", 3);
    }

    private static Docente docente() {
        return new Docente(1, "Ana", "Matematicas");
    }

    private static class RegistroGrupoDao extends GrupoDao {
        private int registrosGuardados;

        @Override
        public void guardar(Grupo grupo) {
            registrosGuardados++;
        }
    }
}
