package com.uniajc.vista;

import com.uniajc.controlador.ControladorGrupo;
import com.uniajc.modelo.*;
import java.util.Objects;
import java.util.Scanner;

public class VistaGrupo {
    static final String[] CAMPOS = {"ID de materia", "ID de docente", "Aula", "Horario"};
    private final Scanner entrada;
    private final ControladorGrupo controlador;

    public VistaGrupo(Scanner entrada, ControladorGrupo controlador) {
        this.entrada = entrada;
        this.controlador = controlador;
    }

    public void iniciar() {
        while (true) {
            System.out.println("=== Grupos ===");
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

    private Grupo leerRegistro(int id) {
        String[] campos = new String[CAMPOS.length];
        for (int i = 0; i < CAMPOS.length; i++) {
            System.out.print(CAMPOS[i] + ": ");
            campos[i] = entrada.nextLine().trim();
        }
        return crear(id, campos);
    }

    private void mostrar(Grupo dato) {
        System.out.println(dato.getIdGrupo() + " | " + String.join(" | ", valores(dato)));
    }

    static Grupo crear(int id, String[] campos) {
        return new Grupo(id, new Materia(Integer.parseInt(campos[0]), null, 0), new Docente(Integer.parseInt(campos[1]), null, null), campos[2], campos[3]);
    }

    static String[] valores(Grupo dato) {
        return new String[]{Objects.toString(dato.getMateria().getIdMateria(), ""), Objects.toString(dato.getDocente().getIdDocente(), ""), Objects.toString(dato.getAula(), ""), Objects.toString(dato.getHorario(), "")};
    }
}
