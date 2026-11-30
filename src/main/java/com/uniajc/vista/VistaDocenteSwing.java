package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.modelo.Docente;

public class VistaDocenteSwing extends JPanel {
    private final ControladorDocente controlador;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"ID", "Nombre", "Especialidad", "Correo electronico"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private List<Docente> registros = new ArrayList<>();

    public VistaDocenteSwing(ControladorDocente controlador) {
        super(new BorderLayout());
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de docentes es obligatorio.");
        }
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
        String valor = JOptionPane.showInputDialog(this, "ID del docente");
        if (valor == null) {
            return;
        }
        Optional<Docente> docente = controlador.buscarPorId(Integer.parseInt(valor.trim()));
        if (docente.isPresent()) {
            mostrar(List.of(docente.get()));
        } else {
            mostrar(List.of());
            JOptionPane.showMessageDialog(this, "No se encontro el docente.");
        }
    }

    private void mostrar(List<Docente> docentes) {
        registros = new ArrayList<>(docentes);
        modelo.setRowCount(0);
        for (Docente docente : docentes) {
            modelo.addRow(new Object[] {docente.getIdDocente(), docente.getNombre(),
                    docente.getEspecialidad(), docente.getEmail()});
        }
    }

    private Docente seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona un docente.");
        }
        return registros.get(tabla.convertRowIndexToModel(fila));
    }

    private void formulario(Docente actual) {
        JPanel panel = new JPanel(new GridLayout(0, 1));
        String[] etiquetas = VistaDocente.CAMPOS;
        String[] valores = actual == null ? new String[etiquetas.length] : VistaDocente.valores(actual);
        JTextField[] campos = new JTextField[etiquetas.length];
        for (int i = 0; i < etiquetas.length; i++) {
            campos[i] = new JTextField(actual == null ? "" : valores[i], 25);
            panel.add(new JLabel(etiquetas[i]));
            panel.add(campos[i]);
        }

        while (JOptionPane.showConfirmDialog(this, panel, "Datos del docente",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            for (int i = 0; i < campos.length; i++) {
                valores[i] = campos[i].getText().trim();
            }
            Docente docente = VistaDocente.crear(actual == null ? 0 : actual.getIdDocente(), valores);
            try {
                if (actual == null) {
                    controlador.registrar(docente);
                } else {
                    controlador.actualizar(docente);
                }
                JOptionPane.showMessageDialog(this,
                        actual == null ? "Docente registrado." : "Docente actualizado.");
                cargar();
                return;
            } catch (IllegalArgumentException error) {
                mostrarError(error);
            } catch (IllegalStateException error) {
                mostrarError(error);
                return;
            }
        }
    }

    private void eliminar() {
        Docente docente = seleccionado();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar el docente seleccionado?",
                "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            controlador.eliminar(docente.getIdDocente());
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
