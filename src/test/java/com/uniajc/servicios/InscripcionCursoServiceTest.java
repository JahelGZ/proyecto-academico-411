package com.uniajc.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.uniajc.dao.InscripcionCursoDao;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.InscripcionCurso;

class InscripcionCursoServiceTest {
    @Test
    void aceptaNotaPendienteYLimitesDeCalificacion() {
        RegistroInscripcionDao dao = new RegistroInscripcionDao();
        InscripcionCursoService servicio = new InscripcionCursoService(dao);

        servicio.registrar(inscripcion(null, "ACTIVO"));
        servicio.registrar(inscripcion(new BigDecimal("0.00"), "REPROBADO"));
        servicio.registrar(inscripcion(new BigDecimal("5.00"), "APROBADO"));

        assertEquals(3, dao.registrosGuardados);
    }

    @Test
    void rechazaNotasFueraDeRangoOMasDeDosDecimales() {
        InscripcionCursoService servicio =
                new InscripcionCursoService(new RegistroInscripcionDao());
        List<BigDecimal> notasInvalidas = List.of(
                new BigDecimal("-0.01"),
                new BigDecimal("5.01"),
                new BigDecimal("4.125"));

        for (BigDecimal nota : notasInvalidas) {
            assertThrows(IllegalArgumentException.class,
                    () -> servicio.registrar(inscripcion(nota, "ACTIVO")));
        }
    }

    @Test
    void rechazaEstadoNoPermitido() {
        InscripcionCursoService servicio =
                new InscripcionCursoService(new RegistroInscripcionDao());

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(inscripcion(null, "PENDIENTE")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(inscripcion(null, "activo")));
    }

    @Test
    void rechazaRelacionesAusentesOConIdInvalido() {
        InscripcionCursoService servicio =
                new InscripcionCursoService(new RegistroInscripcionDao());

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new InscripcionCurso(0, null, grupo(), null, "ACTIVO")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new InscripcionCurso(0, estudiante(), null, null, "ACTIVO")));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(new InscripcionCurso(
                        0, new Estudiante(0, "Ana", "Pérez", "ana@uniajc.edu.co"),
                        grupo(), null, "ACTIVO")));
    }

    @Test
    void rechazaBuscarPorIdNoPositivo() {
        InscripcionCursoService servicio =
                new InscripcionCursoService(new RegistroInscripcionDao());

        assertThrows(IllegalArgumentException.class, () -> servicio.buscarPorId(0));
    }

    private static InscripcionCurso inscripcion(BigDecimal nota, String estado) {
        return new InscripcionCurso(0, estudiante(), grupo(), nota, estado);
    }

    private static Estudiante estudiante() {
        return new Estudiante(1, "Ana", "Pérez", "ana@uniajc.edu.co");
    }

    private static Grupo grupo() {
        return new Grupo(1, null, null, "A101", "Lunes 9:00");
    }

    private static class RegistroInscripcionDao extends InscripcionCursoDao {
        private int registrosGuardados;

        @Override
        public void guardar(InscripcionCurso inscripcion) {
            registrosGuardados++;
        }
    }
}
