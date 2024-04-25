package pe.edu.pucp.redex.algorithm.aco;

import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SistemaVuelos {
    // Suponemos que cada par de aeropuertos puede tener hasta 10 vuelos como máximo
    private static final int MAX_VUELOS = 100;
    private List<Vuelo>[][] vuelos; // Duración y capacidad
    private int[][] contadorVuelos; // Contador de vuelos actuales para cada par de ciudades
    public static final int NUM_AEROPUERTOS = 30;
    private String[] codigosAeropuertos = {
            "SKBO", "SEQM", "SVMI", "SBBR", "SPIM", "SLLP", "SCEL", "SABE",
            "SGAS", "SUAA", "LATI", "EDDI", "LOWW", "EBCI", "UMMS", "LBSF",
            "LKPR", "LDZA", "EKCH", "EHAM", "VIDP", "RKSI", "VTBS", "OMDB",
            "ZBAA", "RJTT", "WMKK", "WSSS", "WIII", "RPLL"
    };

    public SistemaVuelos() {
        int n = codigosAeropuertos.length;
        vuelos = new ArrayList[n][n];
        contadorVuelos = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                vuelos[i][j] = new ArrayList<>();
            }
        }
    }
    public void cargarVuelosDesdeArchivo(String path) {
        try {
            File file = new File("src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v3.txt");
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
        String horaSalida = partes[2]; // Hora de salida como String
        String horaLlegada = partes[3];
        int duracion = calcularDuracion(partes[2], partes[3]);
        int capacidad = Integer.parseInt(partes[4]);

        if (contadorVuelos[idxOrigen][idxDestino] < MAX_VUELOS) {
            Vuelo vuelo = new Vuelo(duracion, capacidad, parsearHora(horaSalida), parsearHora(horaLlegada));
            vuelos[idxOrigen][idxDestino].add(vuelo);
            contadorVuelos[idxOrigen][idxDestino]++;
        }
    }

    public List<Vuelo> getVuelos(int origen, int destino) {
        List<Vuelo> vuelosDisponibles = vuelos[origen][destino];
      /*  // Imprimir el contenido de la lista de vuelos
        System.out.println("Vuelos disponibles desde " + codigosAeropuertos[origen] + " a " + codigosAeropuertos[destino] + ":");
        for (Vuelo vuelo : vuelosDisponibles) {
            System.out.println(vuelo.toString());
        }*/
        return vuelosDisponibles;
    }

    public int getIndex(String codigo) {
        for (int i = 0; i < codigosAeropuertos.length; i++) {
            if (codigosAeropuertos[i].equals(codigo)) {
                return i;
            }
        }
        return -1; // No encontrado
    }

    public String getCodigoAeropuerto(int index) {
        return codigosAeropuertos[index];
    }

    private int calcularDuracion(String horaSalida, String horaLlegada) {
        int duracion = LocalTime.parse(horaLlegada).toSecondOfDay() - LocalTime.parse(horaSalida).toSecondOfDay();
        if (duracion < 0) duracion += 86400; // Sumar 24 horas en segundos si es necesario
        return duracion / 60; // Convertir a minutos
    }

    private int parsearHora(String horaStr) {
        String[] partesHora = horaStr.split(":");
        int hora = Integer.parseInt(partesHora[0]);
        int minutos = Integer.parseInt(partesHora[1]);
        return hora * 3600 + minutos * 60; // Convertir a segundos desde la medianoche
    }
}
