package com.uniajc.servicios;

import com.uniajc.dao.InscripcionCursoDao;
import com.uniajc.modelo.InscripcionCurso;
import java.math.BigDecimal;
import java.util.Set;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class InscripcionCursoService {
    private static final Set<String> ESTADOS = Set.of("ACTIVO", "APROBADO", "REPROBADO", "CANCELADO");
    private final InscripcionCursoDao dao;

    public InscripcionCursoService(InscripcionCursoDao dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    public void registrar(InscripcionCurso dato) {
        validar(dato);
        dao.guardar(dato);
    }

    public List<InscripcionCurso> obtenerTodos() {
        return dao.obtenerTodos();
    }

    public Optional<InscripcionCurso> buscarPorId(int id) {
        validarId(id);
        return dao.buscarPorId(id);
    }

    public void actualizar(InscripcionCurso dato) {
        validar(dato);
        validarId(dato.getIdInscripcion());
        dao.actualizar(dato);
    }

    public void eliminar(int id) {
        validarId(id);
        dao.eliminar(id);
    }

    private void validar(InscripcionCurso dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El registro es obligatorio.");
        }
        if (dato.getEstudiante() == null || dato.getGrupo() == null) {
            throw new IllegalArgumentException("Seleccione un estudiante y un grupo.");
        }
        validarId(dato.getEstudiante().getIdEstudiante());
        validarId(dato.getGrupo().getIdGrupo());
        BigDecimal nota = dato.getNotaFinal();
        if (nota != null && (nota.signum() < 0 || nota.compareTo(BigDecimal.valueOf(5)) > 0
                || nota.stripTrailingZeros().scale() > 2)) {
            throw new IllegalArgumentException("La nota debe estar entre 0 y 5 y tener máximo dos decimales.");
        }
        if (dato.getEstado() == null || !ESTADOS.contains(dato.getEstado())) {
            throw new IllegalArgumentException("El estado de la inscripción no es válido.");
        }
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }
}
