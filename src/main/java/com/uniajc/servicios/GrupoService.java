package com.uniajc.servicios;

import com.uniajc.dao.GrupoDao;
import com.uniajc.modelo.Grupo;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GrupoService {
    private final GrupoDao dao;

    public GrupoService(GrupoDao dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    public void registrar(Grupo dato) {
        validar(dato);
        dao.guardar(dato);
    }

    public List<Grupo> obtenerTodos() {
        return dao.obtenerTodos();
    }

    public Optional<Grupo> buscarPorId(int id) {
        validarId(id);
        return dao.buscarPorId(id);
    }

    public void actualizar(Grupo dato) {
        validar(dato);
        validarId(dato.getIdGrupo());
        dao.actualizar(dato);
    }

    public void eliminar(int id) {
        validarId(id);
        dao.eliminar(id);
    }

    private void validar(Grupo dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El registro es obligatorio.");
        }
        if (dato.getMateria() == null || dato.getDocente() == null) {
            throw new IllegalArgumentException("Seleccione una materia y un docente.");
        }
        validarId(dato.getMateria().getIdMateria());
        validarId(dato.getDocente().getIdDocente());
        validarTexto(dato.getAula(), 50, "aula");
        validarTexto(dato.getHorario(), 100, "horario");
    }

    private void validarId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("El ID debe ser mayor que cero.");
        }
    }

    private void validarTexto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank() || valor.length() > maximo) {
            throw new IllegalArgumentException("El campo " + campo + " debe tener entre 1 y " + maximo + " caracteres.");
        }
    }
}
