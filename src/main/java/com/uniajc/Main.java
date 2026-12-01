package com.uniajc;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorDocente;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcionCurso;
import com.uniajc.controlador.ControladorMateria;
import com.uniajc.dao.GrupoDao;
import com.uniajc.dao.InscripcionCursoDao;
import com.uniajc.db.ConexionDatabase;
import com.uniajc.servicios.GrupoService;
import com.uniajc.servicios.InscripcionCursoService;
import com.uniajc.vista.VistaDocente;
import com.uniajc.vista.VistaMateria;
import com.uniajc.vista.VistaPrincipalSwing;
import com.uniajc.vista.VistaEstudiante;
import com.uniajc.vista.VistaGrupo;
import com.uniajc.vista.VistaInscripcionCurso;
import java.util.Scanner;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        var estudiantes = new ControladorEstudiante();
        var docentes = new ControladorDocente();
        var materias = new ControladorMateria();
        var grupos = new ControladorGrupo(new GrupoService(new GrupoDao()));
        var inscripciones = new ControladorInscripcionCurso(new InscripcionCursoService(new InscripcionCursoDao()));
        if (args.length > 0 && "--consola".equals(args[0])) {
            iniciarConsola(estudiantes, docentes, materias, grupos, inscripciones);
        } else {
            SwingUtilities.invokeLater(() -> new VistaPrincipalSwing(
                    estudiantes, docentes, materias, grupos, inscripciones).setVisible(true));
        }
    }

    private static void iniciarConsola(ControladorEstudiante estudiantes, ControladorDocente docentes,
                                       ControladorMateria materias, ControladorGrupo grupos,
                                       ControladorInscripcionCurso inscripciones) {
        try (Scanner entrada = new Scanner(System.in)) {
            while (true) {
                System.out.println("1. Estudiantes  2. Docentes  3. Materias  4. Grupos  5. Inscripciones  0. Salir");
                if (!entrada.hasNextLine()) {
                    return;
                }
                switch (entrada.nextLine().trim()) {
                    case "1" -> new VistaEstudiante(entrada, estudiantes).iniciar();
                    case "2" -> new VistaDocente(entrada, docentes).iniciar();
                    case "3" -> new VistaMateria(entrada, materias).iniciar();
                    case "4" -> new VistaGrupo(entrada, grupos).iniciar();
                    case "5" -> new VistaInscripcionCurso(
                            entrada, inscripciones, estudiantes, grupos).iniciar();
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
