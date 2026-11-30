package com.uniajc.vista;

import com.uniajc.controlador.ControladorInscripcionCurso;
import com.uniajc.modelo.InscripcionCurso;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class VistaInscripcionCursoSwing extends JPanel {
    private final ControladorInscripcionCurso controlador;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Estudiante", "Grupo", "Nota", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private List<InscripcionCurso> registros = new ArrayList<>();

    public VistaInscripcionCursoSwing(ControladorInscripcionCurso controlador) {
        super(new BorderLayout());
        this.controlador = controlador;
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel botones = new JPanel();
        agregarBoton(botones, "Listar", () -> ejecutar(this::cargar));
        agregarBoton(botones, "Buscar por ID", () -> ejecutar(this::buscar));
        agregarBoton(botones, "Registrar", () -> ejecutar(() -> formulario(null)));
        agregarBoton(botones, "Editar", () -> ejecutar(() -> formulario(seleccionado())));
        agregarBoton(botones, "Eliminar", () -> ejecutar(this::eliminar));
        add(botones, BorderLayout.SOUTH);
    }

    private void agregarBoton(JPanel panel, String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(evento -> accion.run());
        panel.add(boton);
    }

    private void cargar() {
        mostrar(controlador.obtenerTodos());
    }

    private void buscar() {
        String id = JOptionPane.showInputDialog(this, "ID del registro");
        if (id != null) {
            mostrar(controlador.buscarPorId(Integer.parseInt(id.trim())).stream().toList());
        }
    }

    private void mostrar(List<InscripcionCurso> datos) {
        registros = datos;
        modelo.setRowCount(0);
        for (InscripcionCurso dato : datos) {
            String[] valores = VistaInscripcionCurso.valores(dato);
            modelo.addRow(new Object[]{dato.getIdInscripcion(), valores[0], valores[1], valores[2], valores[3]});
        }
    }

    private InscripcionCurso seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona una fila.");
        }
        return registros.get(tabla.convertRowIndexToModel(fila));
    }

    private void formulario(InscripcionCurso actual) {
        JPanel panel = new JPanel(new GridLayout(0, 1));
        String[] etiquetas = VistaInscripcionCurso.CAMPOS;
        JTextField[] campos = new JTextField[etiquetas.length];
        String[] valores = actual == null ? new String[etiquetas.length] : VistaInscripcionCurso.valores(actual);
        for (int i = 0; i < etiquetas.length; i++) {
            campos[i] = new JTextField(valores[i], 25);
            panel.add(new JLabel(etiquetas[i]));
            panel.add(campos[i]);
        }
        while (JOptionPane.showConfirmDialog(this, panel, "Datos del registro",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                for (int i = 0; i < campos.length; i++) {
                    valores[i] = campos[i].getText().trim();
                }
                InscripcionCurso dato = VistaInscripcionCurso.crear(actual == null ? 0 : actual.getIdInscripcion(), valores);
                if (actual == null) {
                    controlador.registrar(dato);
                } else {
                    controlador.actualizar(dato);
                }
            } catch (IllegalArgumentException | IllegalStateException error) {
                mostrarError(error);
                continue;
            }
            cargar();
            return;
        }
    }

    private void eliminar() {
        InscripcionCurso dato = seleccionado();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el registro?", "Confirmar",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            controlador.eliminar(dato.getIdInscripcion());
            cargar();
        }
    }

    private void ejecutar(Runnable accion) {
        try {
            accion.run();
        } catch (IllegalArgumentException | IllegalStateException error) {
            mostrarError(error);
        }
    }

    private void mostrarError(RuntimeException error) {
        JOptionPane.showMessageDialog(this, error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
