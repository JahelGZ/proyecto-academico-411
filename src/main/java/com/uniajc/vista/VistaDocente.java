package com.uniajc.vista;

import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorDocente;
import com.uniajc.modelo.Docente;

public class VistaDocente {
    static final String[] CAMPOS = {"Nombre", "Especialidad", "Correo electronico"};
    private final Scanner entrada;
    private final ControladorDocente controlador;

    public VistaDocente(Scanner entrada, ControladorDocente controlador) {
        if (entrada == null || controlador == null) {
            throw new IllegalArgumentException("La entrada y el controlador son obligatorios.");
        }
        this.entrada = entrada;
        this.controlador = controlador;
    }

    public void iniciar() {
        while (entrada.hasNextLine()) {
            System.out.println("=== Docentes ===");
            System.out.println("1. Listar  2. Buscar por ID  3. Registrar  4. Editar  5. Eliminar  0. Volver");
            try {
                switch (entrada.nextLine().trim()) {
                    case "1" -> controlador.obtenerTodos().forEach(this::mostrar);
                    case "2" -> buscar();
                    case "3" -> registrar();
                    case "4" -> actualizar();
                    case "5" -> eliminar();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Opcion invalida.");
                }
            } catch (IllegalArgumentException | IllegalStateException error) {
                System.out.println(error.getMessage());
            }
        }
    }

    private void buscar() {
        Optional<Docente> docente = controlador.buscarPorId(leerId());
        if (docente.isPresent()) {
            mostrar(docente.get());
        } else {
            System.out.println("No se encontro el docente.");
        }
    }

    private void registrar() {
        Docente docente = leerRegistro(0, null);
        controlador.registrar(docente);
        System.out.println("Docente registrado con ID " + docente.getIdDocente() + ".");
    }

    private void actualizar() {
        int id = leerId();
        Optional<Docente> actual = controlador.buscarPorId(id);
        if (actual.isEmpty()) {
            System.out.println("No se encontro el docente.");
            return;
        }
        controlador.actualizar(leerRegistro(id, actual.get()));
        System.out.println("Docente actualizado.");
    }

    private void eliminar() {
        int id = leerId();
        if (controlador.buscarPorId(id).isEmpty()) {
            System.out.println("No se encontro el docente.");
            return;
        }
        System.out.print("Escribe SI para confirmar: ");
        if ("SI".equalsIgnoreCase(leerLinea())) {
            controlador.eliminar(id);
            System.out.println("Docente eliminado.");
        }
    }

    private int leerId() {
        System.out.print("ID: ");
        try {
            return Integer.parseInt(leerLinea());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El ID debe ser un numero entero.", error);
        }
    }

    private Docente leerRegistro(int id, Docente actual) {
        String[] valores = actual == null ? new String[CAMPOS.length] : valores(actual);
        for (int i = 0; i < CAMPOS.length; i++) {
            System.out.print(CAMPOS[i] + (actual == null ? ": " : " [" + valores[i] + "]: "));
            String valor = leerLinea();
            if (actual != null && valor != null && valor.isEmpty()) {
                continue;
            }
            valores[i] = valor;
        }
        return crear(id, valores);
    }

    private String leerLinea() {
        return entrada.hasNextLine() ? entrada.nextLine().trim() : null;
    }

    private void mostrar(Docente docente) {
        System.out.printf("%d | %s | %s | %s%n", docente.getIdDocente(),
                docente.getNombre(), docente.getEspecialidad(), docente.getEmail());
    }

    static Docente crear(int id, String[] valores) {
        return new Docente(id, valores[0], valores[1], valores[2]);
    }

    static String[] valores(Docente docente) {
        return new String[] {docente.getNombre(), docente.getEspecialidad(), docente.getEmail()};
    }
}
