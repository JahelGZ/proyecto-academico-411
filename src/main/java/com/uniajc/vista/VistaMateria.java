package com.uniajc.vista;

import java.util.Optional;
import java.util.Scanner;

import com.uniajc.controlador.ControladorMateria;
import com.uniajc.modelo.Materia;

public class VistaMateria {
    static final String[] CAMPOS = {"Nombre de la materia", "Creditos (1-10)"};
    private final Scanner entrada;
    private final ControladorMateria controlador;

    public VistaMateria(Scanner entrada, ControladorMateria controlador) {
        if (entrada == null || controlador == null) {
            throw new IllegalArgumentException("La entrada y el controlador son obligatorios.");
        }
        this.entrada = entrada;
        this.controlador = controlador;
    }

    public void iniciar() {
        while (entrada.hasNextLine()) {
            System.out.println("=== Materias ===");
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
        Optional<Materia> materia = controlador.buscarPorId(leerId());
        if (materia.isPresent()) {
            mostrar(materia.get());
        } else {
            System.out.println("No se encontro la materia.");
        }
    }

    private void registrar() {
        Materia materia = leerRegistro(0, null);
        controlador.registrar(materia);
        System.out.println("Materia registrada con ID " + materia.getIdMateria() + ".");
    }

    private void actualizar() {
        int id = leerId();
        Optional<Materia> actual = controlador.buscarPorId(id);
        if (actual.isEmpty()) {
            System.out.println("No se encontro la materia.");
            return;
        }
        controlador.actualizar(leerRegistro(id, actual.get()));
        System.out.println("Materia actualizada.");
    }

    private void eliminar() {
        int id = leerId();
        if (controlador.buscarPorId(id).isEmpty()) {
            System.out.println("No se encontro la materia.");
            return;
        }
        System.out.print("Escribe SI para confirmar: ");
        if ("SI".equalsIgnoreCase(leerLinea())) {
            controlador.eliminar(id);
            System.out.println("Materia eliminada.");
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

    private Materia leerRegistro(int id, Materia actual) {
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

    private void mostrar(Materia materia) {
        System.out.printf("%d | %s | %d creditos%n",
                materia.getIdMateria(), materia.getNombreMateria(), materia.getCreditos());
    }

    static Materia crear(int id, String[] valores) {
        try {
            return new Materia(id, valores[0], Integer.parseInt(valores[1]));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Los creditos deben ser un numero entero.", error);
        }
    }

    static String[] valores(Materia materia) {
        return new String[] {materia.getNombreMateria(), String.valueOf(materia.getCreditos())};
    }
}
