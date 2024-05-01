package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDateTime;
import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SistemaVuelos {
    // Suponemos que cada par de aeropuertos puede tener hasta 10 vuelos como máximo
    private static final int MAX_VUELOS = 100;
    public List<Vuelo>[][] vuelos; // Duración y capacidad
    private int[][] contadorVuelos; // Contador de vuelos actuales para cada par de ciudades

    public String[] getCodigosAeropuertos() {
        return codigosAeropuertos;
    }

    public static final int NUM_AEROPUERTOS = 30;
    private String[] codigosAeropuertos = {
            "SKBO", "SEQM", "SVMI", "SBBR", "SPIM", "SLLP", "SCEL", "SABE",
            "SGAS", "SUAA", "LATI", "EDDI", "LOWW", "EBCI", "UMMS", "LBSF",
            "LKPR", "LDZA", "EKCH", "EHAM", "VIDP", "RKSI", "VTBS", "OMDB",
            "ZBAA", "RJTT", "WMKK", "WSSS", "WIII", "RPLL"
    };

    private List<Vuelo> vuelosRegistrados;
    private ArrayList<Aeropuerto> aeropuertos;

    public SistemaVuelos() {
        int n = codigosAeropuertos.length;
        vuelos = new ArrayList[n][n];
        contadorVuelos = new int[n][n];
        vuelosRegistrados = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                vuelos[i][j] = new ArrayList<>();
            }
        }
        aeropuertos = new ArrayList<>();
    }
    public void cargarDatos(String pathAeropuertos, String pathVuelos, int numDias) {
        ArrayList<Aeropuerto> aeropuertosCargados = LectorArchivos.LeerAeropuertos(pathAeropuertos);
        if (aeropuertosCargados  != null) {
            this.aeropuertos = aeropuertosCargados; // Actualizar la lista de aeropuertos en SistemaVuelos
            cargarVuelosDesdeArchivo(pathVuelos, aeropuertosCargados, numDias);//cargamos todos los vuelos
        } else {
            System.err.println("Error al cargar los aeropuertos.");
        }
    }
    public void cargarVuelosDesdeArchivo(String path, ArrayList<Aeropuerto> aeropuertos, int numDias) {
        try {
            File file = new File(path);
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String data = scanner.nextLine();
                agregarVuelo(data, aeropuertos, numDias);
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Archivo no encontrado: " + path);
            e.printStackTrace();
        }
    }
    public void agregarVuelo(String data, ArrayList<Aeropuerto> aeropuertos, int numDias) {
        String[] partes = data.split("-");
        int idxOrigen = getIndex(partes[0]);
        int idxDestino = getIndex(partes[1]);
        String horaSalida = partes[2]; // Hora de salida como String
        String horaLlegada = partes[3];
        LocalDateTime localDateTimeHoraSalida = parsearHora(horaSalida);
        LocalDateTime localDateTimeHoraLlegada = parsearHora(horaLlegada);
        int duracion = calcularDuracion(partes[2], partes[3]);
        int capacidad = Integer.parseInt(partes[4]);
        // Obtener los objetos Aeropuerto correspondientes al aeropuerto de origen y destino
        Aeropuerto aeropuertoOrigen = buscarAeropuertoPorCodigo(partes[0], aeropuertos);
        Aeropuerto aeropuertoDestino = buscarAeropuertoPorCodigo(partes[1], aeropuertos);
        //System.out.println("Aeropuertos cargados111" + aeropuertoOrigen.toString());
        //System.out.println("Aeropuertos cargados222" + aeropuertoDestino.toString());
        // Obtener la diferencia horaria con respecto al GMT para el aeropuerto de origen y destino
        int diferenciaHorariaOrigen = Integer.parseInt(aeropuertoOrigen.getHorario());
        int diferenciaHorariaDestino = Integer.parseInt(aeropuertoDestino.getHorario());
        //System.out.println("Diferencia horaria origen: " + diferenciaHorariaOrigen);
        //System.out.println("Diferencia horaria destino: " + diferenciaHorariaDestino);
        //Sumar al localDateTimeHoraSalida la diferencia horaria del origen


        localDateTimeHoraSalida = localDateTimeHoraSalida.plusHours(-diferenciaHorariaOrigen);
        //Sumar al localDateTimeHoraLlegada la diferencia horaria del destino
        localDateTimeHoraLlegada = localDateTimeHoraLlegada.plusHours(-diferenciaHorariaDestino);
        //System.out.println("Coninente: "+aeropuertoOrigen.getContinente());
        //Si estan en el mismo contiente seteamos la variable intercontinental a false

        //if(localDateTimeHoraLlegada.isBefore(localDateTimeHoraSalida)){
        //    localDateTimeHoraLlegada = localDateTimeHoraLlegada.plusDays(1);
        //}

        if (contadorVuelos[idxOrigen][idxDestino] < MAX_VUELOS) {
            //Vuelo vuelo = new Vuelo(duracion, capacidad, localDateTimeHoraSalida, localDateTimeHoraLlegada,idxOrigen,idxDestino);
            //System.out.println("Vuelo: "+vuelo.getHoraSalida());
            for (int i = 1; i <= numDias; i++) {
                Vuelo vuelo = new Vuelo(duracion, capacidad, localDateTimeHoraSalida.plusDays(i-1), localDateTimeHoraLlegada.plusDays(i-1),idxOrigen,idxDestino);
                System.out.println("Vuelo: "+localDateTimeHoraSalida.plusDays(i-1) + " - Hora llegada dia: "+i+ " "+ localDateTimeHoraLlegada.plusDays(i-1));
                vuelos[idxOrigen][idxDestino].add(vuelo);
                contadorVuelos[idxOrigen][idxDestino]++;
            }
            //vuelos[idxOrigen][idxDestino].add(vuelo);
            //contadorVuelos[idxOrigen][idxDestino]++;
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

    private LocalDateTime parsearHora(String horaStr) {
        String[] partesHora = horaStr.split(":");
        int hora = Integer.parseInt(partesHora[0]);
        int minutos = Integer.parseInt(partesHora[1]);
        // Se asume que quieres el 1 de enero de 2024
        return LocalDateTime.of(2024, 1, 4, hora, minutos);
    }

    public static LocalDateTime convertirDesdeMinutos(int minutosDesdeMedianoche) {
        int horas = minutosDesdeMedianoche / 60;
        int minutos = minutosDesdeMedianoche % 60;

        LocalDateTime hoy = LocalDateTime.now();

        // Si las horas exceden 24, ajusta el día y las horas
        if (horas >= 24) {
            hoy = hoy.plusDays(horas / 24);
            horas = horas % 24;
        }

        // Construye y devuelve el LocalDateTime
        return hoy.withHour(horas).withMinute(minutos).withSecond(0).withNano(0);
    }
    private Aeropuerto buscarAeropuertoPorCodigo(String codigo, ArrayList<Aeropuerto> aeropuertos) {
        for (Aeropuerto aeropuerto : aeropuertos) {
            if (aeropuerto.getCodigo().equals(codigo)) {
                return aeropuerto;
            }
        }
        return null; // Si no se encuentra el aeropuerto
    }
    public void imprimirVuelosCargados() {
        for (int i = 0; i < NUM_AEROPUERTOS; i++) {
            for (int j = 0; j < NUM_AEROPUERTOS; j++) {
                List<Vuelo> vuelosDesdeOrigen = vuelos[i][j];
                for (Vuelo vuelo : vuelosDesdeOrigen) {
                    System.out.println("Origen: " + getCodigoAeropuerto(i) + " - Destino: " + getCodigoAeropuerto(j));
                    System.out.println("Hora de salida: " + vuelo.getHoraSalida());
                    System.out.println("Hora de llegada: " + vuelo.getHoraLlegada());
                    System.out.println("Duración: " + vuelo.getDuracion() + " minutos");
                    System.out.println("Capacidad: " + vuelo.getCapacidadTotal());
                    System.out.println("--------------------------------------");
                }
            }
        }
    }
    public ArrayList<Aeropuerto> getAeropuertos() {
        return aeropuertos;
    }

}
