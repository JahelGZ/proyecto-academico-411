package com.uniajc.vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcionCurso;
import com.uniajc.controlador.ControladorMateria;

public class VistaPrincipalSwing extends JFrame {
    private static final String ESTUDIANTES = "estudiantes";
    private static final String DOCENTES = "docentes";
    private static final String MATERIAS = "materias";
    private static final String GRUPOS = "grupos";
    private static final String INSCRIPCIONES = "inscripciones";

    public VistaPrincipalSwing(ControladorEstudiante estudiantes, ControladorDocente docentes,
                               ControladorMateria materias, ControladorGrupo grupos,
                               ControladorInscripcionCurso inscripciones) {
        super("Sistema Académico UNIAJC");
        if (estudiantes == null || docentes == null || materias == null
                || grupos == null || inscripciones == null) {
            throw new IllegalArgumentException("Todos los controladores son obligatorios.");
        }

        CardLayout tarjetas = new CardLayout();
        JPanel contenido = new JPanel(tarjetas);
        contenido.add(new VistaEstudianteSwing(estudiantes), ESTUDIANTES);
        contenido.add(new VistaDocenteSwing(docentes), DOCENTES);
        contenido.add(new VistaMateriaSwing(materias), MATERIAS);
        contenido.add(new VistaGrupoSwing(grupos), GRUPOS);
        contenido.add(new VistaInscripcionCursoSwing(inscripciones, estudiantes, grupos), INSCRIPCIONES);

        JPanel opciones = new JPanel(new GridLayout(0, 1, 0, 8));
        ButtonGroup grupoBotones = new ButtonGroup();
        agregarOpcion(opciones, grupoBotones, "Estudiantes", ESTUDIANTES, tarjetas, contenido, true);
        agregarOpcion(opciones, grupoBotones, "Docentes", DOCENTES, tarjetas, contenido, false);
        agregarOpcion(opciones, grupoBotones, "Materias", MATERIAS, tarjetas, contenido, false);
        agregarOpcion(opciones, grupoBotones, "Grupos", GRUPOS, tarjetas, contenido, false);
        agregarOpcion(opciones, grupoBotones, "Inscripciones", INSCRIPCIONES, tarjetas, contenido, false);

        JPanel menu = new JPanel(new BorderLayout(0, 12));
        menu.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        menu.setPreferredSize(new Dimension(190, 0));
        menu.add(new JLabel("Módulos", SwingConstants.CENTER), BorderLayout.NORTH);
        menu.add(opciones, BorderLayout.CENTER);

        JPanel principal = new JPanel(new BorderLayout(12, 0));
        principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        principal.add(menu, BorderLayout.WEST);
        principal.add(contenido, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(principal);
        setSize(1120, 650);
        setLocationRelativeTo(null);
    }

    private void agregarOpcion(JPanel panel, ButtonGroup grupo, String etiqueta,
                               String modulo, CardLayout tarjetas, JPanel contenido,
                               boolean seleccionada) {
        JToggleButton boton = new JToggleButton(etiqueta, seleccionada);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.addActionListener(evento -> tarjetas.show(contenido, modulo));
        grupo.add(boton);
        panel.add(boton);
    }
}
