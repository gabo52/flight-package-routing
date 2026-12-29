package pe.edu.pucp.redex.algorithm.aco;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.VueloRepository;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.UncheckedIOException;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@Service
public class SistemaVuelos {

    @Autowired
    private AeropuertoRepository aeropuertoRepository;
    @Autowired
    private VueloRepository vueloRepository;
    // Suponemos que cada par de aeropuertos puede tener hasta 10 vuelos como máximo
    private static final int MAX_VUELOS = 100;
    public List<Vuelo>[][] vuelos; // Duración y capacidad
    private int[][] contadorVuelos; // Contador de vuelos actuales para cada par de ciudades

    public String[] getCodigosAeropuertos() {
        return codigosAeropuertos;
    }

    public static final int NUM_AEROPUERTOS = 30;
    // Horas que un paquete ocupa el almacén de destino antes de que lo recojan
    public static final int HORAS_EN_DESTINO = 1;
    private List<Vuelo> vuelosPorSalida = new ArrayList<>();
    private String[] codigosAeropuertos = {
            "SKBO", "SEQM", "SVMI", "SBBR", "SPIM", "SLLP", "SCEL", "SABE",
            "SGAS", "SUAA", "LATI", "EDDI", "LOWW", "EBCI", "UMMS", "LBSF",
            "LKPR", "LDZA", "EKCH", "EHAM", "VIDP", "OSDI", "OERK", "OMDB",
            "OAKB", "OOMS", "OYSN", "OPKC", "UBBB", "OJAI"
    };

    private List<Vuelo> vuelosRegistrados;
    private ArrayList<Aeropuerto> aeropuertos;

    public SistemaVuelos() {
        vaciarVuelos();
        vuelosRegistrados = new ArrayList<>();
        aeropuertos = new ArrayList<>();
    }

    private void vaciarVuelos() {
        int n = codigosAeropuertos.length;
        vuelos = new ArrayList[n][n];
        contadorVuelos = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                vuelos[i][j] = new ArrayList<>();
            }
        }
    }
    public void cargarDatos(String pathAeropuertos, String pathVuelos, int numDias) {
        ArrayList<Aeropuerto> aeropuertosCargados = LectorArchivos.LeerAeropuertos(pathAeropuertos);
        LocalDate fechaIni = LocalDate.of(2024,1,2);
        if (aeropuertosCargados  != null) {
            this.aeropuertos = aeropuertosCargados; // Actualizar la lista de aeropuertos en SistemaVuelos
             cargarVuelosDesdeArchivo(pathVuelos, aeropuertosCargados,fechaIni, numDias, false);//cargamos todos los vuelos
        } else {
            System.err.println("Error al cargar los aeropuertos.");
        }
    }

    //TODO crear funcion cargar datos BD que carguen vuelos y aeropuertos desde archivos
    //Luego de esto probar realizar envios por postman y debe retornarse la ruta solucion
    // Sincronizado: este servicio es compartido y dos cargas simultáneas corromperían sus listas
    public synchronized void cargarDatosBD(String pathAeropuertos, String pathVuelos,LocalDate dia, int numDias) {
        vaciarVuelos();
        long numAeropuertos = aeropuertoRepository.count();
        List<Aeropuerto> aeropuertosCargados;
        if(numAeropuertos>0){
            System.out.println("Ya existen aeropuertos en la base de datos. Cantidad: " + numAeropuertos);
            // También los desactivados: el archivo de vuelos incluye a todos
            aeropuertosCargados = new ArrayList<>(aeropuertoRepository.findAll());
            // Los vuelos se cargan de nuevo, así que la ocupación de la planificación anterior ya no vale
            aeropuertosCargados.forEach(aeropuerto -> aeropuerto.getAlmacenamientoPorIntervalo().clear());
        }else{
            aeropuertosCargados = LectorArchivos.LeerAeropuertos(pathAeropuertos);
            if (aeropuertosCargados != null) {
                // Son registros nuevos: la base de datos asigna el id, en el mismo orden que el archivo
                aeropuertosCargados.forEach(aeropuerto -> aeropuerto.setIdAeropuerto(0));
            }
        }

        ArrayList<Aeropuerto> aeropuertos = (ArrayList<Aeropuerto>)aeropuertosCargados;
        if (aeropuertosCargados  != null) {
            this.aeropuertos = aeropuertos; // Actualizar la lista de aeropuertos en SistemaVuelos
            aeropuertoRepository.saveAll(aeropuertosCargados);
            cargarVuelosDesdeArchivo(pathVuelos, aeropuertos,dia, numDias, true);//cargamos todos los vuelos
        } else {
            throw new IllegalStateException("No se pudieron leer los aeropuertos de " + pathAeropuertos);
        }
    }

    public synchronized void cargarVuelosDesdeArchivo(String path, ArrayList<Aeropuerto> aeropuertos,LocalDate dia, int numDias, boolean cargaBD) {
        try {
            File file = new File(path);
            Scanner scanner = new Scanner(file);
            List<Vuelo> vuelosCargados = new ArrayList<>();
            int contadorVuelos =0;
            int contadorBatch = 0;
            while (scanner.hasNextLine()) {
                String data = scanner.nextLine();
                agregarVuelo(data, aeropuertos, numDias,cargaBD,vuelosCargados,dia);
                contadorVuelos+=numDias;
                if(contadorVuelos /  50000 >= 1){
                    if(cargaBD){
                        vueloRepository.saveAll(vuelosCargados);
                        vuelosCargados.clear();
                        contadorBatch++;
                        contadorVuelos = contadorVuelos %50000;
                        System.out.println("Batch de vuelo nro "+ contadorBatch + " cargado.");
                    }
                    System.gc();
                }
            }
            scanner.close();
            ordenarVuelos();
            if(cargaBD && !vuelosCargados.isEmpty()){
                vueloRepository.saveAll(vuelosCargados);
            }
        } catch (FileNotFoundException e) {
            throw new UncheckedIOException("Archivo no encontrado: " + path, e);
        }
    }
    public void agregarVuelo(String data, ArrayList<Aeropuerto> aeropuertos, int numDias,boolean cargaBD,
                             List<Vuelo> vuelosCargados,LocalDate diaReferencia) {

        String[] partes = data.split("-");
        int idxOrigen = getIndex(partes[0]);
        int idxDestino = getIndex(partes[1]);
        String horaSalida = partes[2]; // Hora de salida como String
        String horaLlegada = partes[3];
        LocalDateTime localDateTimeHoraSalida = parsearHora(horaSalida,diaReferencia);
        LocalDateTime localDateTimeHoraLlegada = parsearHora(horaLlegada,diaReferencia);

        int capacidad = Integer.parseInt(partes[4]);

        // Obtener los objetos Aeropuerto correspondientes al aeropuerto de origen y destino
        Aeropuerto aeropuertoOrigen = buscarAeropuertoPorCodigo(partes[0], aeropuertos);
        Aeropuerto aeropuertoDestino = buscarAeropuertoPorCodigo(partes[1], aeropuertos);

        // Obtener la diferencia horaria con respecto al GMT para el aeropuerto de origen y destino
        int diferenciaHorariaOrigen = Integer.parseInt(aeropuertoOrigen.getHorario());
        int diferenciaHorariaDestino = Integer.parseInt(aeropuertoDestino.getHorario());

        localDateTimeHoraSalida = localDateTimeHoraSalida.plusHours(-diferenciaHorariaOrigen);
        localDateTimeHoraLlegada = localDateTimeHoraLlegada.plusHours(-diferenciaHorariaDestino);

        while(localDateTimeHoraLlegada.isBefore(localDateTimeHoraSalida)){
            localDateTimeHoraLlegada = localDateTimeHoraLlegada.plusDays(1);
        }

        int duracion = (int)ChronoUnit.MINUTES.between(localDateTimeHoraSalida, localDateTimeHoraLlegada);

        for (int i = 0; i <= numDias; i++) {
            LocalDateTime vueloHoraSalida = localDateTimeHoraSalida.plusDays(i);
            LocalDateTime vueloHoraLlegada = localDateTimeHoraLlegada.plusDays(i);
            //Capacidad -250 + 100 = -150
            Vuelo vuelo = new Vuelo(duracion, 120, vueloHoraSalida, vueloHoraLlegada,idxOrigen+1,idxDestino+1,"Confirmado");
            //System.out.println("Vuelo: "+localDateTimeHoraSalida.plusDays(i-1) + " - Hora llegada dia: "+i+ " "+ localDateTimeHoraLlegada.plusDays(i-1));
            vuelos[idxOrigen][idxDestino].add(vuelo);
            contadorVuelos[idxOrigen][idxDestino]++;
            if(cargaBD){
                vuelosCargados.add(vuelo);
            }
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

    private int calcularDuracion(LocalDateTime horaSalida, LocalDateTime horaLlegada) {
        long duracion = ChronoUnit.MINUTES.between(horaSalida, horaLlegada);
        return (int) duracion; // Convertir a minutos
    }

    private LocalDateTime parsearHora(String horaStr,LocalDate dia) {
        String[] partesHora = horaStr.split(":");
        int hora = Integer.parseInt(partesHora[0]);
        int minutos = Integer.parseInt(partesHora[1]);
        // Se asume que quieres el 3 de enero de 2024
        return LocalDateTime.of(dia.getYear(), dia.getMonth(), dia.getDayOfMonth(), hora, minutos,0);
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

    // Devuelve null si el aeropuerto no existe o está desactivado
    public Aeropuerto getAeropuerto(int id) {
        // Lo normal es que esté en la posición id - 1; si falta alguno, los siguientes se desplazan
        if (id >= 1 && id <= aeropuertos.size() && aeropuertos.get(id - 1).getIdAeropuerto() == id) {
            return aeropuertos.get(id - 1);
        }
        for (Aeropuerto aeropuerto : aeropuertos) {
            if (aeropuerto.getIdAeropuerto() == id) {
                return aeropuerto;
            }
        }
        return null;
    }

    private boolean sePuedeUsar(int idAeropuerto) {
        return idAeropuerto <= NUM_AEROPUERTOS && getAeropuerto(idAeropuerto) != null;
    }

    // Los aeropuertos se cargan antes: se descartan los vuelos de los que están desactivados
    public void cargarVuelosDesdeBD(List<Vuelo> vuelos){
        for(Vuelo _vuelo: vuelos){
            if (!sePuedeUsar(_vuelo.getOrigen()) || !sePuedeUsar(_vuelo.getDestino())) {
                continue;
            }
            int idxOrigen = _vuelo.getOrigen()-1;
            int idxDestino = _vuelo.getDestino()-1;
            this.vuelos[idxOrigen][idxDestino].add(_vuelo);
            contadorVuelos[idxOrigen][idxDestino]++;
        }
        ordenarVuelos();
    }

    // En cada ruta, primero el que llega antes; en la lista general, primero el que sale antes
    private void ordenarVuelos() {
        vuelosPorSalida = new ArrayList<>();
        for (List<Vuelo>[] vuelosDesdeOrigen : vuelos) {
            for (List<Vuelo> vuelosDeRuta : vuelosDesdeOrigen) {
                vuelosDeRuta.sort(Comparator.comparing(Vuelo::getHoraLlegada).thenComparing(Vuelo::getHoraSalida));
                vuelosPorSalida.addAll(vuelosDeRuta);
            }
        }
        vuelosPorSalida.sort(Comparator.comparing(Vuelo::getHoraSalida));
    }

    /** Vuelos que salen después de la hora indicada, por orden de salida. */
    public List<Vuelo> getVuelosDesde(LocalDateTime hora) {
        int inicio = 0;
        int fin = vuelosPorSalida.size();
        while (inicio < fin) {
            int medio = (inicio + fin) / 2;
            if (vuelosPorSalida.get(medio).getHoraSalida().isAfter(hora)) {
                fin = medio;
            } else {
                inicio = medio + 1;
            }
        }
        return vuelosPorSalida.subList(inicio, vuelosPorSalida.size());
    }

    /** Indica si unos paquetes que están en el origen del vuelo desde esa hora pueden tomarlo. */
    public boolean admite(Vuelo vuelo, int destinoFinal, LocalDateTime enOrigenDesde, int cantPaquetes,
                          LocalDateTime horaLimiteLlegada) {
        LocalDateTime llegada = vuelo.getHoraLlegada();
        return enOrigenDesde.isBefore(vuelo.getHoraSalida())
                && vuelo.getCapacidadDisponible() >= cantPaquetes
                && llegada.isBefore(horaLimiteLlegada)
                && getAeropuerto(vuelo.getOrigen()).verificarDisponibilidadAlmacenamiento(
                        enOrigenDesde, vuelo.getHoraSalida(), cantPaquetes)
                && (vuelo.getDestino() != destinoFinal || getAeropuerto(destinoFinal).verificarDisponibilidadAlmacenamiento(
                        llegada, llegada.plusHours(HORAS_EN_DESTINO), cantPaquetes));
    }

    /** Indica si se podría llegar a tiempo con los vuelos y los almacenes vacíos. */
    public boolean hayVuelosATiempo(int origen, int destino, LocalDateTime desde, LocalDateTime horaLimiteLlegada) {
        if (origen == destino) {
            return false; // Un viaje de ida y vuelta no es una entrega
        }
        Map<Integer, LocalDateTime> llegadas = new HashMap<>();
        llegadas.put(origen, desde);
        for (Vuelo vuelo : getVuelosDesde(desde)) {
            if (!vuelo.getHoraSalida().isBefore(horaLimiteLlegada)) {
                break; // Los siguientes salen aún más tarde
            }
            LocalDateTime enOrigen = llegadas.get(vuelo.getOrigen());
            if (enOrigen == null || !enOrigen.isBefore(vuelo.getHoraSalida())
                    || !vuelo.getHoraLlegada().isBefore(horaLimiteLlegada)) {
                continue;
            }
            if (vuelo.getDestino() == destino) {
                return true;
            }
            llegadas.merge(vuelo.getDestino(), vuelo.getHoraLlegada(), (a, b) -> a.isBefore(b) ? a : b);
        }
        return false;
    }

    /** Ocupa las plazas de los vuelos y el espacio de los almacenes donde esperan los paquetes. */
    public void reservar(List<Vuelo> ruta, int cantPaquetes, LocalDateTime horaDespacho) {
        LocalDateTime enAeropuertoDesde = horaDespacho;
        for (Vuelo vuelo : ruta) {
            vuelo.setCapacidadDisponible(vuelo.getCapacidadDisponible() - cantPaquetes);
            getAeropuerto(vuelo.getOrigen()).registrarAlmacenamiento(enAeropuertoDesde, vuelo.getHoraSalida(), cantPaquetes);
            enAeropuertoDesde = vuelo.getHoraLlegada();
        }
        getAeropuerto(ruta.get(ruta.size() - 1).getDestino()).registrarAlmacenamiento(
                enAeropuertoDesde, enAeropuertoDesde.plusHours(HORAS_EN_DESTINO), cantPaquetes);
    }

    /** Deshace una reserva hecha con los mismos datos. */
    public void liberar(List<Vuelo> ruta, int cantPaquetes, LocalDateTime horaDespacho) {
        LocalDateTime enAeropuertoDesde = horaDespacho;
        for (Vuelo vuelo : ruta) {
            vuelo.setCapacidadDisponible(vuelo.getCapacidadDisponible() + cantPaquetes);
            getAeropuerto(vuelo.getOrigen()).liberarAlmacenamiento(enAeropuertoDesde, vuelo.getHoraSalida(), cantPaquetes);
            enAeropuertoDesde = vuelo.getHoraLlegada();
        }
        getAeropuerto(ruta.get(ruta.size() - 1).getDestino()).liberarAlmacenamiento(
                enAeropuertoDesde, enAeropuertoDesde.plusHours(HORAS_EN_DESTINO), cantPaquetes);
    }

    public void cargarAeropuertosDesdeBD(List<Aeropuerto> aeropuertos){
        this.aeropuertos = (ArrayList<Aeropuerto>) aeropuertos;
    }
}
