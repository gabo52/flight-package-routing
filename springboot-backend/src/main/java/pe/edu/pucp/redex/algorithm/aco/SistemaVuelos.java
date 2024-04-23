package pe.edu.pucp.redex.algorithm.aco;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Scanner;

public class SistemaVuelos {
    // Suponemos que cada par de aeropuertos puede tener hasta 10 vuelos como máximo
    private static final int MAX_VUELOS = 10;
    private int[][][] vuelos; // Duración y capacidad
    private int[][] contadorVuelos; // Contador de vuelos actuales para cada par de ciudades

    private String[] codigosAeropuertos = {
            "SKBO", "SEQM", "SVMI", "SBBR", "SPIM", "SLLP", "SCEL", "SABE",
            "SGAS", "SUAA", "LATI", "EDDI", "LOWW", "EBCI", "UMMS", "LBSF",
            "LKPR", "LDZA", "EKCH", "EHAM", "VIDP", "RKSI", "VTBS", "OMDB",
            "ZBAA", "RJTT", "WMKK", "WSSS", "WIII", "RPLL"
    };

    public SistemaVuelos() {
        int n = codigosAeropuertos.length;
        vuelos = new int[n][n][MAX_VUELOS * 2]; // Cada vuelo tiene dos datos: duración y capacidad
        contadorVuelos = new int[n][n];
    }
    public void cargarVuelosDesdeArchivo(String path) {
        try {
            File file = new File("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt");
            Scanner scanner = new Scanner(file);

            while (scanner.hasNextLine()) {
                String data = scanner.nextLine();
                agregarVuelo(data);
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Archivo no encontrado: " + path);
            e.printStackTrace();
        }
    }

    public void agregarVuelo(String data) {
        String[] partes = data.split("-");
        int idxOrigen = getIndex(partes[0]);
        int idxDestino = getIndex(partes[1]);
        int duracion = calcularDuracion(partes[2], partes[3]);
        int capacidad = Integer.parseInt(partes[4]);

        if (contadorVuelos[idxOrigen][idxDestino] < MAX_VUELOS) {
            int index = contadorVuelos[idxOrigen][idxDestino];
            vuelos[idxOrigen][idxDestino][index * 2] = duracion;
            vuelos[idxOrigen][idxDestino][index * 2 + 1] = capacidad;
            contadorVuelos[idxOrigen][idxDestino]++;
        }
    }

    private int getIndex(String codigo) {
        for (int i = 0; i < codigosAeropuertos.length; i++) {
            if (codigosAeropuertos[i].equals(codigo)) {
                return i;
            }
        }
        return -1; // No encontrado
    }

    private int calcularDuracion(String horaSalida, String horaLlegada) {
        int duracion = LocalTime.parse(horaLlegada).toSecondOfDay() - LocalTime.parse(horaSalida).toSecondOfDay();
        if (duracion < 0) duracion += 86400; // Sumar 24 horas en segundos si es necesario
        return duracion / 60; // Convertir a minutos
    }
    public void imprimirVuelos() {
        for (int i = 0; i < codigosAeropuertos.length; i++) {
            for (int j = 0; j < codigosAeropuertos.length; j++) {
                for (int k = 0; k < contadorVuelos[i][j]; k++) {
                    System.out.println("Vuelo de " + codigosAeropuertos[i] + " a " + codigosAeropuertos[j] +
                            ": Duración = " + vuelos[i][j][k * 2] + " min, Capacidad = " + vuelos[i][j][k * 2 + 1]);
                }
            }
        }
    }
    public void imprimirVuelosDesde(String codigoAeropuerto) {
        int idxOrigen = getIndex(codigoAeropuerto);
        if (idxOrigen == -1) {
            System.out.println("Aeropuerto no encontrado: " + codigoAeropuerto);
            return;
        }

        System.out.println("Vuelos saliendo de " + codigoAeropuerto + ":");
        for (int j = 0; j < codigosAeropuertos.length; j++) {
            for (int k = 0; k < contadorVuelos[idxOrigen][j]; k++) {
                int duracion = vuelos[idxOrigen][j][k * 2];
                int capacidad = vuelos[idxOrigen][j][k * 2 + 1];
                System.out.println("A " + codigosAeropuertos[j] + " - Duración: " + duracion + " min, Capacidad: " + capacidad);
            }
        }
    }

    public void imprimirVuelosHacia(String codigoAeropuerto) {
        int idxDestino = getIndex(codigoAeropuerto);
        if (idxDestino == -1) {
            System.out.println("Aeropuerto no encontrado: " + codigoAeropuerto);
            return;
        }

        System.out.println("Vuelos llegando a " + codigoAeropuerto + ":");
        for (int i = 0; i < codigosAeropuertos.length; i++) {
            for (int k = 0; k < contadorVuelos[i][idxDestino]; k++) {
                int duracion = vuelos[i][idxDestino][k * 2];
                int capacidad = vuelos[i][idxDestino][k * 2 + 1];
                System.out.println("De " + codigosAeropuertos[i] + " - Duración: " + duracion + " min, Capacidad: " + capacidad);
            }
        }
    }

    public int[][] calcularMatrizMedianas() {
        int n = codigosAeropuertos.length;
        int[][] medianas = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (contadorVuelos[i][j] > 0) {
                    int[] duraciones = new int[contadorVuelos[i][j]];
                    for (int k = 0; k < contadorVuelos[i][j]; k++) {
                        duraciones[k] = vuelos[i][j][k * 2]; // Duración está almacenada en las posiciones pares
                    }
                    Arrays.sort(duraciones);
                    medianas[i][j] = calcularMediana(duraciones);
                } else {
                    medianas[i][j] = -1; // Indicador de que no hay conexión
                }
            }
        }
        return medianas;
    }

    private int calcularMediana(int[] duraciones) {
        int mid = duraciones.length / 2;
        if (duraciones.length % 2 == 1) {
            return duraciones[mid];
        } else {
            return (duraciones[mid - 1] + duraciones[mid]) / 2;
        }
    }

}

