package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.modelo.Estudiante;

public class VistaEstudianteSwing extends JPanel {
    private final ControladorEstudiante controlador;
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JTextField campoBusqueda;

    public VistaEstudianteSwing(ControladorEstudiante controlador) {
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador de estudiantes es obligatorio.");
        }
        this.controlador = controlador;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        campoBusqueda = new JTextField(24);
        JButton botonBuscar = new JButton("Buscar");
        JButton botonActualizar = new JButton("Actualizar lista");
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar por ID, nombre, apellido o correo:"));
        panelBusqueda.add(campoBusqueda);
        panelBusqueda.add(botonBuscar);
        panelBusqueda.add(botonActualizar);
        add(panelBusqueda, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[] {"ID", "Nombre", "Apellido", "Correo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JButton botonRegistrar = new JButton("Registrar");
        JButton botonEditar = new JButton("Editar");
        JButton botonEliminar = new JButton("Eliminar");
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelAcciones.add(botonRegistrar);
        panelAcciones.add(botonEditar);
        panelAcciones.add(botonEliminar);
        add(panelAcciones, BorderLayout.SOUTH);

        botonBuscar.addActionListener(evento -> cargarEstudiantes());
        botonActualizar.addActionListener(evento -> {
            campoBusqueda.setText("");
            cargarEstudiantes();
        });
        botonRegistrar.addActionListener(evento -> mostrarFormulario(false));
        botonEditar.addActionListener(evento -> mostrarFormulario(true));
        botonEliminar.addActionListener(evento -> eliminarEstudiante());

        cargarEstudiantes();
    }

    private void cargarEstudiantes() {
        try {
            List<Estudiante> estudiantes = controlador.obtenerTodos();
            String busqueda = campoBusqueda.getText().trim().toLowerCase(Locale.ROOT);
            modeloTabla.setRowCount(0);

            for (Estudiante estudiante : estudiantes) {
                String datos = (estudiante.getIdEstudiante() + " " + estudiante.getNombre() + " "
                        + estudiante.getApellido() + " " + estudiante.getEmail()).toLowerCase(Locale.ROOT);
                if (busqueda.isEmpty() || datos.contains(busqueda)) {
                    modeloTabla.addRow(new Object[] {
                            estudiante.getIdEstudiante(), estudiante.getNombre(),
                            estudiante.getApellido(), estudiante.getEmail()
                    });
                }
            }
        } catch (IllegalStateException error) {
            mostrarError(error);
        }
    }

    private void mostrarFormulario(boolean edicion) {
        Estudiante estudiante;
        if (edicion) {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                mostrarAviso("Seleccione un estudiante para editar.");
                return;
            }
            int id = (int) modeloTabla.getValueAt(fila, 0);
            Optional<Estudiante> encontrado;
            try {
                encontrado = controlador.buscarPorId(id);
            } catch (IllegalStateException error) {
                mostrarError(error);
                return;
            }
            if (encontrado.isEmpty()) {
                mostrarAviso("El estudiante seleccionado ya no existe.");
                cargarEstudiantes();
                return;
            }
            estudiante = encontrado.get();
        } else {
            estudiante = new Estudiante();
        }

        JTextField campoNombre = new JTextField(valor(estudiante.getNombre()), 20);
        JTextField campoApellido = new JTextField(valor(estudiante.getApellido()), 20);
        JTextField campoEmail = new JTextField(valor(estudiante.getEmail()), 20);
        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("Nombre:"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("Apellido:"));
        formulario.add(campoApellido);
        formulario.add(new JLabel("Correo electronico:"));
        formulario.add(campoEmail);

        int resultado = JOptionPane.showConfirmDialog(this, formulario,
                edicion ? "Editar estudiante" : "Registrar estudiante",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resultado != JOptionPane.OK_OPTION) {
            return;
        }

        estudiante.setNombre(campoNombre.getText().trim());
        estudiante.setApellido(campoApellido.getText().trim());
        estudiante.setEmail(campoEmail.getText().trim());
        try {
            if (edicion) {
                controlador.actualizarEstudiante(estudiante);
            } else {
                controlador.registrarEstudiante(estudiante);
            }
            JOptionPane.showMessageDialog(this,
                    edicion ? "Estudiante actualizado." : "Estudiante registrado.",
                    "Operacion exitosa", JOptionPane.INFORMATION_MESSAGE);
            cargarEstudiantes();
        } catch (IllegalArgumentException | IllegalStateException error) {
            mostrarError(error);
        }
    }

    private void eliminarEstudiante() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            mostrarAviso("Seleccione un estudiante para eliminar.");
            return;
        }

        int id = (int) modeloTabla.getValueAt(fila, 0);
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Esta seguro de eliminar el estudiante seleccionado?",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controlador.eliminarEstudiante(id);
            cargarEstudiantes();
        } catch (IllegalArgumentException | IllegalStateException error) {
            mostrarError(error);
        }
    }

    private String valor(String texto) {
        return texto == null ? "" : texto;
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Estudiantes", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(RuntimeException error) {
        JOptionPane.showMessageDialog(this, error.getMessage(),
                "No se pudo completar la operacion", JOptionPane.ERROR_MESSAGE);
    }
}
