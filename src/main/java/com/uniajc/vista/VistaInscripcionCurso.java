package com.uniajc.vista;

import com.uniajc.controlador.ControladorInscripcionCurso;
import com.uniajc.modelo.*;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;
import java.util.Scanner;

public class VistaInscripcionCurso {
    static final String[] CAMPOS = {"ID de estudiante", "ID de grupo", "Nota (vacía si está pendiente)", "Estado (ACTIVO, APROBADO, REPROBADO, CANCELADO)"};
    private final Scanner entrada;
    private final ControladorInscripcionCurso controlador;

    public VistaInscripcionCurso(Scanner entrada, ControladorInscripcionCurso controlador) {
        this.entrada = entrada;
        this.controlador = controlador;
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
        String[] campos = new String[CAMPOS.length];
        for (int i = 0; i < CAMPOS.length; i++) {
            System.out.print(CAMPOS[i] + ": ");
            campos[i] = entrada.nextLine().trim();
        }
        return crear(id, campos);
    }

    private void mostrar(InscripcionCurso dato) {
        System.out.println(dato.getIdInscripcion() + " | " + String.join(" | ", valores(dato)));
    }

    static InscripcionCurso crear(int id, String[] campos) {
        return new InscripcionCurso(id, new Estudiante(Integer.parseInt(campos[0]), null, null, null), new Grupo(Integer.parseInt(campos[1]), null, null, null, null), campos[2].isBlank() ? null : new BigDecimal(campos[2].replace(',', '.')), campos[3].isBlank() ? "ACTIVO" : campos[3].toUpperCase(Locale.ROOT));
    }

    static String[] valores(InscripcionCurso dato) {
        return new String[]{Objects.toString(dato.getEstudiante().getIdEstudiante(), ""), Objects.toString(dato.getGrupo().getIdGrupo(), ""), Objects.toString(dato.getNotaFinal(), ""), Objects.toString(dato.getEstado(), "")};
    }
}
