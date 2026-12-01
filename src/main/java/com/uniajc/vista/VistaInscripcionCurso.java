package com.uniajc.vista;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.controlador.ControladorInscripcionCurso;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.InscripcionCurso;
import com.uniajc.modelo.Materia;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

public class VistaInscripcionCurso {
    private final Scanner entrada;
    private final ControladorInscripcionCurso controlador;
    private final ControladorEstudiante estudiantes;
    private final ControladorGrupo grupos;

    public VistaInscripcionCurso(Scanner entrada, ControladorInscripcionCurso controlador,
                                 ControladorEstudiante estudiantes, ControladorGrupo grupos) {
        if (entrada == null || controlador == null || estudiantes == null || grupos == null) {
            throw new IllegalArgumentException("La entrada y los controladores son obligatorios.");
        }
        this.entrada = entrada;
        this.controlador = controlador;
        this.estudiantes = estudiantes;
        this.grupos = grupos;
    }

    public void iniciar() {
        while (true) {
            System.out.println("=== Inscripciones ===");
            System.out.println("1. Listar  2. Buscar por ID  3. Registrar  4. Editar  5. Eliminar  0. Volver");
            if (!entrada.hasNextLine()) {
                return;
            }
            try {
                switch (entrada.nextLine().trim()) {
                    case "1" -> controlador.obtenerTodos().forEach(this::mostrar);
                    case "2" -> controlador.buscarPorId(leerId()).ifPresentOrElse(
                            this::mostrar, () -> System.out.println("Registro no encontrado."));
                    case "3" -> controlador.registrar(leerRegistro(0));
                    case "4" -> controlador.actualizar(leerRegistro(leerId()));
                    case "5" -> {
                        int id = leerId();
                        System.out.print("Escribe SI para confirmar: ");
                        if (entrada.nextLine().trim().equalsIgnoreCase("SI")) {
                            controlador.eliminar(id);
                        }
                    }
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opción inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException error) {
                System.out.println(error.getMessage());
            }
        }
    }

    private int leerId() {
        System.out.print("ID: ");
        return Integer.parseInt(entrada.nextLine().trim());
    }

    private InscripcionCurso leerRegistro(int id) {
        Estudiante estudiante = seleccionarEstudiante();
        Grupo grupo = seleccionarGrupo();
        System.out.print("Nota final (vacía si está pendiente): ");
        String nota = entrada.nextLine().trim();
        System.out.print("Estado (ACTIVO, APROBADO, REPROBADO, CANCELADO): ");
        String estado = entrada.nextLine().trim();
        return crear(id, estudiante, grupo, nota, estado);
    }

    private Estudiante seleccionarEstudiante() {
        List<Estudiante> disponibles = estudiantes.obtenerTodos();
        if (disponibles.isEmpty()) {
            throw new IllegalStateException("Primero debe registrar al menos un estudiante.");
        }
        System.out.println("Estudiantes disponibles:");
        for (int i = 0; i < disponibles.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, etiquetaEstudiante(disponibles.get(i)));
        }
        return disponibles.get(leerOpcion(disponibles.size(), "Seleccione el numero del estudiante: ") - 1);
    }

    private Grupo seleccionarGrupo() {
        List<Grupo> disponibles = grupos.obtenerTodos();
        if (disponibles.isEmpty()) {
            throw new IllegalStateException("Primero debe registrar al menos un grupo.");
        }
        Map<Integer, Materia> materiasDisponibles = new LinkedHashMap<>();
        for (Grupo grupo : disponibles) {
            materiasDisponibles.putIfAbsent(grupo.getMateria().getIdMateria(), grupo.getMateria());
        }
        List<Materia> materias = new ArrayList<>(materiasDisponibles.values());
        System.out.println("Materias disponibles:");
        for (int i = 0; i < materias.size(); i++) {
            Materia materia = materias.get(i);
            System.out.printf("%d. %s (%d creditos)%n",
                    i + 1, materia.getNombreMateria(), materia.getCreditos());
        }
        Materia materiaSeleccionada = materias.get(
                leerOpcion(materias.size(), "Seleccione el numero de la materia: ") - 1);
        List<Grupo> gruposMateria = disponibles.stream()
                .filter(grupo -> grupo.getMateria().getIdMateria() == materiaSeleccionada.getIdMateria())
                .toList();
        System.out.println("Grupos disponibles:");
        for (int i = 0; i < gruposMateria.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, etiquetaGrupo(gruposMateria.get(i)));
        }
        return gruposMateria.get(
                leerOpcion(gruposMateria.size(), "Seleccione el numero del grupo: ") - 1);
    }

    private int leerOpcion(int cantidad, String mensaje) {
        System.out.print(mensaje);
        int opcion;
        try {
            opcion = Integer.parseInt(entrada.nextLine().trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("La opcion debe ser un numero.", error);
        }
        if (opcion < 1 || opcion > cantidad) {
            throw new IllegalArgumentException("Seleccione una opcion entre 1 y " + cantidad + ".");
        }
        return opcion;
    }

    private void mostrar(InscripcionCurso dato) {
        System.out.println(dato.getIdInscripcion() + " | " + String.join(" | ", valores(dato)));
    }

    static InscripcionCurso crear(int id, Estudiante estudiante, Grupo grupo,
                                  String notaTexto, String estadoTexto) {
        BigDecimal nota = notaTexto == null || notaTexto.isBlank()
                ? null : new BigDecimal(notaTexto.replace(',', '.'));
        String estado = estadoTexto == null || estadoTexto.isBlank()
                ? "ACTIVO" : estadoTexto.toUpperCase(Locale.ROOT);
        return new InscripcionCurso(id, estudiante, grupo, nota, estado);
    }

    static String[] valores(InscripcionCurso dato) {
        return new String[] {etiquetaEstudiante(dato.getEstudiante()),
                etiquetaGrupo(dato.getGrupo()), Objects.toString(dato.getNotaFinal(), ""),
                Objects.toString(dato.getEstado(), "")};
    }

    static String etiquetaEstudiante(Estudiante estudiante) {
        String nombre = (Objects.toString(estudiante.getNombre(), "") + " "
                + Objects.toString(estudiante.getApellido(), "")).trim();
        String correo = Objects.toString(estudiante.getEmail(), "");
        return nombre + (correo.isBlank() ? "" : " <" + correo + ">")
                + " (ID " + estudiante.getIdEstudiante() + ")";
    }

    static String etiquetaGrupo(Grupo grupo) {
        String materia = grupo.getMateria() == null
                ? "Materia" : Objects.toString(grupo.getMateria().getNombreMateria(), "Materia");
        String docente = grupo.getDocente() == null
                ? "Docente" : Objects.toString(grupo.getDocente().getNombre(), "Docente");
        return materia + " | " + docente + " | Aula " + Objects.toString(grupo.getAula(), "")
                + " | " + Objects.toString(grupo.getHorario(), "")
                + " (grupo " + grupo.getIdGrupo() + ")";
    }
}
