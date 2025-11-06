package org.example;

import java.util.*;

class Paciente implements Comparable<Paciente> {
    String nombre;
    int prioridad; // 1 = rojo, 2 = amarillo, 3 = verde
    long horaLlegada; // para desempate según orden de llegada

    public Paciente(String nombre, int prioridad) {
        this.nombre = nombre;
        this.prioridad = prioridad;
        this.horaLlegada = System.currentTimeMillis();
    }

    private String getColorPrioridad() {
        switch (prioridad) {
            case 1: return "Rojo";
            case 2: return "Amarillo";
            case 3: return "Verde";
            default: return "Desconocido";
        }
    }

    @Override
    public int compareTo(Paciente otro) {
        // Primero por prioridad, luego por orden de llegada
        if (this.prioridad == otro.prioridad) {
            return Long.compare(this.horaLlegada, otro.horaLlegada);
        }
        return Integer.compare(this.prioridad, otro.prioridad);
    }

    @Override
    public String toString() {
        return nombre + " (" + getColorPrioridad() + ")";
    }
}

class SalaUrgencias {
    private PriorityQueue<Paciente> colaPacientes;
    private Map<Integer, Integer> contadorPrioridades;
    private Stack<Paciente> historial;
    private List<Paciente> atendidos;

    public SalaUrgencias() {
        colaPacientes = new PriorityQueue<>();
        contadorPrioridades = new HashMap<>();
        contadorPrioridades.put(1, 0);
        contadorPrioridades.put(2, 0);
        contadorPrioridades.put(3, 0);

        historial = new Stack<>();
        atendidos = new ArrayList<>();
    }

    public void registrarPaciente(String nombre, int prioridad) {
        if (prioridad < 1 || prioridad > 3) {
            System.out.println(" Prioridad inválida. Debe ser 1, 2 o 3.");
            return;
        }

        Paciente paciente = new Paciente(nombre, prioridad);
        colaPacientes.add(paciente);
        contadorPrioridades.put(prioridad, contadorPrioridades.get(prioridad) + 1);

        System.out.println(" Paciente registrado: " + paciente);
    }

    public void verSiguiente() {
        Paciente siguiente = colaPacientes.peek();
        if (siguiente != null)
            System.out.println("➡ Siguiente a atender: " + siguiente);
        else
            System.out.println(" No hay pacientes en la sala.");
    }

    public void atenderSiguiente() {
        Paciente atendido = colaPacientes.poll();
        if (atendido != null) {
            contadorPrioridades.put(atendido.prioridad, contadorPrioridades.get(atendido.prioridad) - 1);
            historial.push(atendido);
            atendidos.add(atendido);
            System.out.println(" Atendiendo a: " + atendido);
        } else {
            System.out.println(" No hay pacientes por atender.");
        }
    }

    public void deshacerUltimaAtencion() {
        if (!historial.isEmpty()) {
            Paciente ultimo = historial.pop();
            colaPacientes.add(ultimo);
            atendidos.remove(ultimo);
            contadorPrioridades.put(ultimo.prioridad, contadorPrioridades.get(ultimo.prioridad) + 1);
            System.out.println(" Atención revertida. Paciente reintegrado: " + ultimo);
        } else {
            System.out.println(" No hay atención previa para deshacer.");
        }
    }

    public void mostrarContador() {
        System.out.println(" Pacientes por prioridad:");
        System.out.println("Rojo (1): " + contadorPrioridades.get(1));
        System.out.println("Amarillo (2): " + contadorPrioridades.get(2));
        System.out.println("Verde (3): " + contadorPrioridades.get(3));
    }

    public void mostrarReporte() {
        System.out.println(" --- REPORTE DE PACIENTES ---");

        System.out.println(" Atendidos:");
        if (atendidos.isEmpty())
            System.out.println("Ninguno.");
        else
            atendidos.forEach(p -> System.out.println("- " + p));

        System.out.println(" En espera:");
        if (colaPacientes.isEmpty())
            System.out.println("Ninguno.");
        else
            colaPacientes.forEach(p -> System.out.println("- " + p));
    }

    public static void main(String[] args) {
        SalaUrgencias sala = new SalaUrgencias();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("--- SALA DE URGENCIAS ---");
            System.out.println("1. Registrar paciente");
            System.out.println("2. Ver quién sigue");
            System.out.println("3. Atender siguiente");
            System.out.println("4. Deshacer última atención");
            System.out.println("5. Mostrar contador por prioridad");
            System.out.println("6. Mostrar reporte");
            System.out.println("7. Salir");
            System.out.print("Seleccione una opción: ");

            // Evitar errores si ingresan letras
            if (!sc.hasNextInt()) {
                System.out.println(" Entrada inválida. Intente de nuevo.");
                sc.nextLine();
                continue;
            }

            int opcion = sc.nextInt();
            sc.nextLine(); // limpiar buffer

            switch (opcion) {
                case 1:
                    System.out.print("Nombre del paciente: ");
                    String nombre = sc.nextLine();
                    System.out.print("Ingrese prioridad (1=Rojo, 2=Amarillo, 3=Verde): ");
                    int prioridad = sc.nextInt();
                    sala.registrarPaciente(nombre, prioridad);
                    break;
                case 2:
                    sala.verSiguiente();
                    break;
                case 3:
                    sala.atenderSiguiente();
                    break;
                case 4:
                    sala.deshacerUltimaAtencion();
                    break;
                case 5:
                    sala.mostrarContador();
                    break;
                case 6:
                    sala.mostrarReporte();
                    break;
                case 7:
                    System.out.println(" Saliendo...");
                    return;
                default:
                    System.out.println(" Opción inválida.");
            }
        }
    }
}
