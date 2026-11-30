package com.uniajc;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcionCurso;
import com.uniajc.dao.GrupoDao;
import com.uniajc.dao.InscripcionCursoDao;
import com.uniajc.db.ConexionDatabase;
import com.uniajc.servicios.GrupoService;
import com.uniajc.servicios.InscripcionCursoService;
import com.uniajc.vista.VistaEstudiante;
import com.uniajc.vista.VistaEstudianteSwing;
import com.uniajc.vista.VistaGrupo;
import com.uniajc.vista.VistaGrupoSwing;
import com.uniajc.vista.VistaInscripcionCurso;
import com.uniajc.vista.VistaInscripcionCursoSwing;
import java.util.Scanner;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        var estudiantes = new ControladorEstudiante();
        var grupos = new ControladorGrupo(new GrupoService(new GrupoDao()));
        var inscripciones = new ControladorInscripcionCurso(new InscripcionCursoService(new InscripcionCursoDao()));
        if (args.length > 0 && "--consola".equals(args[0])) {
            iniciarConsola(estudiantes, grupos, inscripciones);
        } else {
            SwingUtilities.invokeLater(() -> {
                var ventana = new JFrame("Sistema Académico");
                var modulos = new JTabbedPane();
                modulos.addTab("Estudiantes", new VistaEstudianteSwing(estudiantes));
                modulos.addTab("Grupos", new VistaGrupoSwing(grupos));
                modulos.addTab("Inscripciones", new VistaInscripcionCursoSwing(inscripciones));
                ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                ventana.setContentPane(modulos);
                ventana.setSize(960, 560);
                ventana.setLocationRelativeTo(null);
                ventana.setVisible(true);
            });
        }
    }

    private static void iniciarConsola(ControladorEstudiante estudiantes, ControladorGrupo grupos,
                                       ControladorInscripcionCurso inscripciones) {
        try (Scanner entrada = new Scanner(System.in)) {
            while (true) {
                System.out.println("1. Estudiantes  2. Grupos  3. Inscripciones  0. Salir");
                if (!entrada.hasNextLine()) {
                    return;
                }
                switch (entrada.nextLine().trim()) {
                    case "1" -> new VistaEstudiante(entrada, estudiantes).iniciar();
                    case "2" -> new VistaGrupo(entrada, grupos).iniciar();
                    case "3" -> new VistaInscripcionCurso(entrada, inscripciones).iniciar();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opción inválida.");
                }
            }
        } finally {
            ConexionDatabase.closeConnection();
        }
    }
}
