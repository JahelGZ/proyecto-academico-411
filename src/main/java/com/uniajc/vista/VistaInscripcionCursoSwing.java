package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcionCurso;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.InscripcionCurso;
import com.uniajc.modelo.Materia;

public class VistaInscripcionCursoSwing extends JPanel {
    private static final String[] ESTADOS = {"ACTIVO", "APROBADO", "REPROBADO", "CANCELADO"};

    private final ControladorInscripcionCurso controlador;
    private final ControladorEstudiante estudiantes;
    private final ControladorGrupo grupos;
    private final JComboBox<Materia> filtroMateria = new JComboBox<>();
    private final JComboBox<Grupo> filtroGrupo = new JComboBox<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"ID", "Estudiante", "Materia y grupo", "Nota final", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private List<InscripcionCurso> registros = new ArrayList<>();
    private List<InscripcionCurso> registrosVisibles = new ArrayList<>();
    private List<Grupo> gruposDisponibles = new ArrayList<>();
    private boolean actualizandoFiltros;

    public VistaInscripcionCursoSwing(ControladorInscripcionCurso controlador,
                                      ControladorEstudiante estudiantes,
                                      ControladorGrupo grupos) {
        super(new BorderLayout());
        if (controlador == null || estudiantes == null || grupos == null) {
            throw new IllegalArgumentException("Todos los controladores son obligatorios.");
        }
        this.controlador = controlador;
        this.estudiantes = estudiantes;
        this.grupos = grupos;
        configurarFiltros();
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel();
        agregarBoton(botones, "Listar", () -> ejecutar(this::cargar));
        agregarBoton(botones, "Buscar por ID", () -> ejecutar(this::buscar));
        agregarBoton(botones, "Registrar", () -> ejecutar(() -> formulario(null)));
        agregarBoton(botones, "Editar", () -> ejecutar(() -> formulario(seleccionado())));
        agregarBoton(botones, "Eliminar", () -> ejecutar(this::eliminar));
        add(botones, BorderLayout.SOUTH);
        ejecutar(this::cargar);
    }

    private void configurarFiltros() {
        filtroMateria.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean conFoco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
                setText(valor instanceof Materia materia ? materia.getNombreMateria() : "Todas las materias");
                return this;
            }
        });
        filtroGrupo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean conFoco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
                setText(valor instanceof Grupo grupo
                        ? VistaInscripcionCurso.etiquetaGrupo(grupo) : "Todos los grupos");
                return this;
            }
        });

        filtroMateria.addActionListener(evento -> {
            if (actualizandoFiltros) {
                return;
            }
            actualizandoFiltros = true;
            actualizarOpcionesGrupos(null);
            actualizandoFiltros = false;
            aplicarFiltros();
        });
        filtroGrupo.addActionListener(evento -> {
            if (!actualizandoFiltros) {
                aplicarFiltros();
            }
        });

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.add(new JLabel("Filtrar por materia:"));
        panelFiltros.add(filtroMateria);
        panelFiltros.add(new JLabel("Filtrar por grupo:"));
        panelFiltros.add(filtroGrupo);
        add(panelFiltros, BorderLayout.NORTH);
    }

    private void agregarBoton(JPanel panel, String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(evento -> accion.run());
        panel.add(boton);
    }

    private void cargar() {
        List<InscripcionCurso> inscripciones = controlador.obtenerTodos();
        gruposDisponibles = grupos.obtenerTodos();
        actualizarOpcionesMaterias();
        mostrar(inscripciones);
    }

    private void buscar() {
        String id = JOptionPane.showInputDialog(this, "ID de la inscripción");
        if (id == null) {
            return;
        }
        Optional<InscripcionCurso> inscripcion =
                controlador.buscarPorId(Integer.parseInt(id.trim()));
        if (inscripcion.isPresent()) {
            mostrar(List.of(inscripcion.get()));
        } else {
            mostrar(List.of());
            JOptionPane.showMessageDialog(this, "No se encontró la inscripción.");
        }
    }

    private void mostrar(List<InscripcionCurso> datos) {
        registros = new ArrayList<>(datos);
        aplicarFiltros();
    }

    private void aplicarFiltros() {
        Materia materiaSeleccionada = (Materia) filtroMateria.getSelectedItem();
        Grupo grupoSeleccionado = (Grupo) filtroGrupo.getSelectedItem();
        modelo.setRowCount(0);
        registrosVisibles = new ArrayList<>();
        for (InscripcionCurso dato : registros) {
            if (materiaSeleccionada != null
                    && dato.getGrupo().getMateria().getIdMateria() != materiaSeleccionada.getIdMateria()) {
                continue;
            }
            if (grupoSeleccionado != null
                    && dato.getGrupo().getIdGrupo() != grupoSeleccionado.getIdGrupo()) {
                continue;
            }
            registrosVisibles.add(dato);
            modelo.addRow(new Object[] {
                    dato.getIdInscripcion(),
                    VistaInscripcionCurso.etiquetaEstudiante(dato.getEstudiante()),
                    VistaInscripcionCurso.etiquetaGrupo(dato.getGrupo()),
                    dato.getNotaFinal() == null ? "Pendiente" : dato.getNotaFinal(),
                    dato.getEstado()
            });
        }
    }

    private InscripcionCurso seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona una inscripción.");
        }
        return registrosVisibles.get(tabla.convertRowIndexToModel(fila));
    }

    private void actualizarOpcionesMaterias() {
        Integer materiaAnterior = filtroMateria.getSelectedItem() instanceof Materia materia
                ? materia.getIdMateria() : null;
        Integer grupoAnterior = filtroGrupo.getSelectedItem() instanceof Grupo grupo
                ? grupo.getIdGrupo() : null;
        Map<Integer, Materia> materiasPorId = new LinkedHashMap<>();
        for (Grupo grupo : gruposDisponibles) {
            if (grupo.getMateria() == null) {
                throw new IllegalStateException("Hay un grupo sin materia asociada.");
            }
            materiasPorId.putIfAbsent(grupo.getMateria().getIdMateria(), grupo.getMateria());
        }

        actualizandoFiltros = true;
        filtroMateria.removeAllItems();
        filtroMateria.addItem(null);
        for (Materia materia : materiasPorId.values()) {
            filtroMateria.addItem(materia);
        }
        seleccionarMateriaFiltro(materiaAnterior);
        actualizarOpcionesGrupos(grupoAnterior);
        actualizandoFiltros = false;
    }

    private void actualizarOpcionesGrupos(Integer grupoAnterior) {
        Materia materiaSeleccionada = (Materia) filtroMateria.getSelectedItem();
        filtroGrupo.removeAllItems();
        filtroGrupo.addItem(null);
        for (Grupo grupo : gruposDisponibles) {
            if (materiaSeleccionada == null
                    || grupo.getMateria().getIdMateria() == materiaSeleccionada.getIdMateria()) {
                filtroGrupo.addItem(grupo);
            }
        }
        if (grupoAnterior != null) {
            for (int i = 1; i < filtroGrupo.getItemCount(); i++) {
                if (filtroGrupo.getItemAt(i).getIdGrupo() == grupoAnterior) {
                    filtroGrupo.setSelectedIndex(i);
                    return;
                }
            }
        }
        filtroGrupo.setSelectedIndex(0);
    }

    private void seleccionarMateriaFiltro(Integer idMateria) {
        if (idMateria != null) {
            for (int i = 1; i < filtroMateria.getItemCount(); i++) {
                if (filtroMateria.getItemAt(i).getIdMateria() == idMateria) {
                    filtroMateria.setSelectedIndex(i);
                    return;
                }
            }
        }
        filtroMateria.setSelectedIndex(0);
    }

    private void formulario(InscripcionCurso actual) {
        List<Estudiante> estudiantesDisponibles = estudiantes.obtenerTodos();
        List<Grupo> gruposDisponibles = grupos.obtenerTodos();
        if (estudiantesDisponibles.isEmpty() || gruposDisponibles.isEmpty()) {
            throw new IllegalStateException("Registra estudiantes, docentes, materias y grupos antes de inscribir.");
        }

        JComboBox<Estudiante> selectorEstudiante =
                new JComboBox<>(estudiantesDisponibles.toArray(new Estudiante[0]));
        selectorEstudiante.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean conFoco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
                if (valor instanceof Estudiante estudiante) {
                    setText(VistaInscripcionCurso.etiquetaEstudiante(estudiante));
                }
                return this;
            }
        });

        Map<Integer, Materia> materiasPorId = new LinkedHashMap<>();
        for (Grupo grupo : gruposDisponibles) {
            if (grupo.getMateria() == null) {
                throw new IllegalStateException("Hay un grupo sin materia asociada.");
            }
            materiasPorId.putIfAbsent(grupo.getMateria().getIdMateria(), grupo.getMateria());
        }
        JComboBox<Materia> selectorMateria =
                new JComboBox<>(materiasPorId.values().toArray(new Materia[0]));
        selectorMateria.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean conFoco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
                if (valor instanceof Materia materia) {
                    setText(materia.getNombreMateria() + " (" + materia.getCreditos() + " créditos)");
                }
                return this;
            }
        });

        JComboBox<Grupo> selectorGrupo = new JComboBox<>();
        selectorGrupo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean conFoco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, conFoco);
                if (valor instanceof Grupo grupo) {
                    setText(VistaInscripcionCurso.etiquetaGrupo(grupo));
                }
                return this;
            }
        });
        selectorMateria.addActionListener(evento ->
                actualizarGrupos(selectorMateria, selectorGrupo, gruposDisponibles));

        if (actual != null) {
            if (!seleccionarEstudiante(selectorEstudiante, actual.getEstudiante().getIdEstudiante())
                    || actual.getGrupo().getMateria() == null
                    || !seleccionarMateria(selectorMateria, actual.getGrupo().getMateria().getIdMateria())) {
                throw new IllegalStateException("No se encontraron los datos actuales de la inscripción.");
            }
        }
        actualizarGrupos(selectorMateria, selectorGrupo, gruposDisponibles);
        if (actual != null && !seleccionarGrupo(selectorGrupo, actual.getGrupo().getIdGrupo())) {
            throw new IllegalStateException("El grupo actual ya no está disponible.");
        }

        JTextField campoNota = new JTextField(
                actual == null || actual.getNotaFinal() == null
                        ? "" : actual.getNotaFinal().toPlainString(), 20);
        JComboBox<String> selectorEstado = new JComboBox<>(ESTADOS);
        if (actual != null) {
            selectorEstado.setSelectedItem(actual.getEstado());
        }

        JPanel panel = new JPanel(new GridLayout(0, 1));
        panel.add(new JLabel("Estudiante:"));
        panel.add(selectorEstudiante);
        panel.add(new JLabel("Materia:"));
        panel.add(selectorMateria);
        panel.add(new JLabel("Grupo / docente / aula / horario:"));
        panel.add(selectorGrupo);
        panel.add(new JLabel("Nota final (vacía si está pendiente):"));
        panel.add(campoNota);
        panel.add(new JLabel("Estado:"));
        panel.add(selectorEstado);

        while (JOptionPane.showConfirmDialog(this, panel, "Datos de la inscripción",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Estudiante estudiante = (Estudiante) selectorEstudiante.getSelectedItem();
                Grupo grupo = (Grupo) selectorGrupo.getSelectedItem();
                if (estudiante == null || grupo == null) {
                    throw new IllegalArgumentException("Selecciona un estudiante y un grupo.");
                }
                InscripcionCurso dato = VistaInscripcionCurso.crear(
                        actual == null ? 0 : actual.getIdInscripcion(), estudiante, grupo,
                        campoNota.getText().trim(), (String) selectorEstado.getSelectedItem());
                if (actual == null) {
                    controlador.registrar(dato);
                } else {
                    controlador.actualizar(dato);
                }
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

    private boolean seleccionarEstudiante(JComboBox<Estudiante> selector, int idEstudiante) {
        for (int i = 0; i < selector.getItemCount(); i++) {
            if (selector.getItemAt(i).getIdEstudiante() == idEstudiante) {
                selector.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }

    private boolean seleccionarGrupo(JComboBox<Grupo> selector, int idGrupo) {
        for (int i = 0; i < selector.getItemCount(); i++) {
            if (selector.getItemAt(i).getIdGrupo() == idGrupo) {
                selector.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }

    private boolean seleccionarMateria(JComboBox<Materia> selector, int idMateria) {
        for (int i = 0; i < selector.getItemCount(); i++) {
            if (selector.getItemAt(i).getIdMateria() == idMateria) {
                selector.setSelectedIndex(i);
                return true;
            }
        }
        return false;
    }

    private void actualizarGrupos(JComboBox<Materia> selectorMateria,
                                  JComboBox<Grupo> selectorGrupo,
                                  List<Grupo> gruposDisponibles) {
        Materia materia = (Materia) selectorMateria.getSelectedItem();
        selectorGrupo.removeAllItems();
        if (materia == null) {
            return;
        }
        for (Grupo grupo : gruposDisponibles) {
            if (grupo.getMateria().getIdMateria() == materia.getIdMateria()) {
                selectorGrupo.addItem(grupo);
            }
        }
    }

    private void eliminar() {
        InscripcionCurso dato = seleccionado();
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar la inscripción seleccionada?",
                "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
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
