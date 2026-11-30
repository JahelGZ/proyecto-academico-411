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

import com.uniajc.controlador.ControladorMateria;
import com.uniajc.modelo.Materia;

public class VistaMateriaSwing extends JPanel {
    private final ControladorMateria controlador;
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"ID", "Nombre", "Creditos"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private List<Materia> registros = new ArrayList<>();

    public VistaMateriaSwing(ControladorMateria controlador) {
        super(new BorderLayout());
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de materias es obligatorio.");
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
        String valor = JOptionPane.showInputDialog(this, "ID de la materia");
        if (valor == null) {
            return;
        }
        Optional<Materia> materia = controlador.buscarPorId(Integer.parseInt(valor.trim()));
        if (materia.isPresent()) {
            mostrar(List.of(materia.get()));
        } else {
            mostrar(List.of());
            JOptionPane.showMessageDialog(this, "No se encontro la materia.");
        }
    }

    private void mostrar(List<Materia> materias) {
        registros = new ArrayList<>(materias);
        modelo.setRowCount(0);
        for (Materia materia : materias) {
            modelo.addRow(new Object[] {
                    materia.getIdMateria(), materia.getNombreMateria(), materia.getCreditos()
            });
        }
    }

    private Materia seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona una materia.");
        }
        return registros.get(tabla.convertRowIndexToModel(fila));
    }

    private void formulario(Materia actual) {
        JPanel panel = new JPanel(new GridLayout(0, 1));
        String[] etiquetas = VistaMateria.CAMPOS;
        String[] valores = actual == null ? new String[etiquetas.length] : VistaMateria.valores(actual);
        JTextField[] campos = new JTextField[etiquetas.length];
        for (int i = 0; i < etiquetas.length; i++) {
            campos[i] = new JTextField(actual == null ? "" : valores[i], 25);
            panel.add(new JLabel(etiquetas[i]));
            panel.add(campos[i]);
        }

        while (JOptionPane.showConfirmDialog(this, panel, "Datos de la materia",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            for (int i = 0; i < campos.length; i++) {
                valores[i] = campos[i].getText().trim();
            }
            Materia materia;
            try {
                materia = VistaMateria.crear(actual == null ? 0 : actual.getIdMateria(), valores);
                if (actual == null) {
                    controlador.registrar(materia);
                } else {
                    controlador.actualizar(materia);
                }
                JOptionPane.showMessageDialog(this,
                        actual == null ? "Materia registrada." : "Materia actualizada.");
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
        Materia materia = seleccionado();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar la materia seleccionada?",
                "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            controlador.eliminar(materia.getIdMateria());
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
