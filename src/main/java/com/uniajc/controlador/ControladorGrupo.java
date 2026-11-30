package com.uniajc.controlador;

import com.uniajc.modelo.Grupo;
import com.uniajc.servicios.GrupoService;
import java.util.List;
import java.util.Optional;

public class ControladorGrupo {
    private final GrupoService servicio;

    public ControladorGrupo(GrupoService servicio) {
        this.servicio = servicio;
    }

    public void registrar(Grupo dato) {
        servicio.registrar(dato);
    }

    public List<Grupo> obtenerTodos() {
        return servicio.obtenerTodos();
    }

    public Optional<Grupo> buscarPorId(int id) {
        return servicio.buscarPorId(id);
    }

    public void actualizar(Grupo dato) {
        servicio.actualizar(dato);
    }

    public void eliminar(int id) {
        servicio.eliminar(id);
    }
}
