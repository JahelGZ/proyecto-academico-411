package com.uniajc.vista;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorEstudiante;
import com.uniajc.modelo.Estudiante;

public class VistaEstudiante {
    private final Scanner entrada;
    private final ControladorEstudiante controlador;

    public VistaEstudiante(Scanner entrada, ControladorEstudiante controlador) {
        if (entrada == null || controlador == null) {
            throw new IllegalArgumentException("La entrada y el controlador son obligatorios.");
        }
        this.entrada = entrada;
        this.controlador = controlador;
    }

    public void iniciar() {
        while (entrada.hasNextLine()) {
            mostrarMenu();
            String opcion = entrada.nextLine().trim();

            try {
                switch (opcion) {
                    case "1" -> listarEstudiantes();
                    case "2" -> buscarEstudiante();
                    case "3" -> registrarEstudiante();
                    case "4" -> actualizarEstudiante();
                    case "5" -> eliminarEstudiante();
                    case "0" -> {
                        System.out.println("Hasta luego.");
                        return;
                    }
                    default -> System.out.println("Seleccione una opcion del menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException error) {
                System.out.println("No se pudo completar la operacion: " + error.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("=== Estudiantes ===");
        System.out.println("1. Listar");
        System.out.println("2. Buscar por ID");
        System.out.println("3. Registrar");
        System.out.println("4. Actualizar");
        System.out.println("5. Eliminar");
        System.out.println("0. Salir");
        System.out.print("Opcion: ");
    }

    private void listarEstudiantes() {
        List<Estudiante> estudiantes = controlador.obtenerTodos();
        if (estudiantes.isEmpty()) {
            System.out.println("No hay estudiantes registrados.");
            return;
        }
        estudiantes.forEach(this::mostrarEstudiante);
    }

    private void buscarEstudiante() {
        int id = leerId();
        Optional<Estudiante> estudiante = controlador.buscarPorId(id);
        if (estudiante.isPresent()) {
            mostrarEstudiante(estudiante.get());
        } else {
            System.out.println("No se encontro un estudiante con ese ID.");
        }
    }

    private void registrarEstudiante() {
        Estudiante estudiante = leerDatos(new Estudiante());
        controlador.registrarEstudiante(estudiante);
        System.out.println("Estudiante registrado con ID " + estudiante.getIdEstudiante() + ".");
    }

    private void actualizarEstudiante() {
        int id = leerId();
        Optional<Estudiante> encontrado = controlador.buscarPorId(id);
        if (encontrado.isEmpty()) {
            System.out.println("No se encontro un estudiante con ese ID.");
            return;
        }

        Estudiante estudiante = leerDatos(encontrado.get());
        controlador.actualizarEstudiante(estudiante);
        System.out.println("Estudiante actualizado.");
    }

    private void eliminarEstudiante() {
        int id = leerId();
        Optional<Estudiante> encontrado = controlador.buscarPorId(id);
        if (encontrado.isEmpty()) {
            System.out.println("No se encontro un estudiante con ese ID.");
            return;
        }

        System.out.print("Confirma la eliminacion (s/n): ");
        if ("s".equalsIgnoreCase(leerLinea())) {
            controlador.eliminarEstudiante(id);
            System.out.println("Estudiante eliminado.");
        } else {
            System.out.println("Operacion cancelada.");
        }
    }

    private Estudiante leerDatos(Estudiante estudiante) {
        System.out.print("Nombre: ");
        estudiante.setNombre(leerLinea());
        System.out.print("Apellido: ");
        estudiante.setApellido(leerLinea());
        System.out.print("Correo electronico: ");
        estudiante.setEmail(leerLinea());
        return estudiante;
    }

    private int leerId() {
        System.out.print("ID del estudiante: ");
        String valor = leerLinea();
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El ID debe ser un numero entero.", error);
        }
    }

    private String leerLinea() {
        return entrada.hasNextLine() ? entrada.nextLine().trim() : null;
    }

    private void mostrarEstudiante(Estudiante estudiante) {
        System.out.printf("ID: %d | Nombre: %s %s | Email: %s%n",
                estudiante.getIdEstudiante(), estudiante.getNombre(),
                estudiante.getApellido(), estudiante.getEmail());
    }
}
