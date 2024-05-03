package pe.edu.pucp.redex.algorithm.aco;

import org.springframework.boot.autoconfigure.couchbase.CouchbaseProperties;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ACO {
    private static final int MAX_ITERATIONS = 100;
    private static final int NUM_ANTS = 100;
    private static final double ALPHA = 0.8; // Importancia de la feromona
    private static final double BETA = 3.0; // Importancia de la visibilidad
    private static final double RHO = 0.7; // Tasa de evaporación de feromonas
    private static final double Q = 100; // Cantidad de feromonas depositadas por cada hormiga
    private static final double INITIAL_PHEROMONE = 0.1; // Nivel inicial de feromona
    private static final double[][] visibility = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];
    private static double[][] pheromones = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];
    private static boolean[][] rutaUsada = new boolean[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];

    //IDEA hay que ver la cantidad de vuelos intercontinentales y los del mismo continente
    public static void procesarEnvios(SistemaVuelos sistemaVuelos, List<Envio> envios){
        int NROENVIOSPROCESADOS = 476;
        if(envios == null){
            System.out.println("Envios no cargados");
            return;
        }
        System.out.println("============================================================");
        List<Envio> enviosNoProcesados = new ArrayList<>();

        for(int i=0; i<NROENVIOSPROCESADOS && i<envios.size();i ++){
            Envio envioActual = envios.get(i);
            int origen = envioActual.getAeropuertoOrigen().getIdAeropuerto() -1;
            int destino = envioActual.getAeropuertoDestino().getIdAeropuerto() -1;
            int numPaquetes = envioActual.getNumeroPaquetes();
            LocalDateTime horaLimiteLlegada = envioActual.getHoraEstimadaLlegada();
            LocalDateTime horaDespacho = envioActual.getHoraRealSalidaOrigen();
            List<Vuelo> vuelos = ACO.findRoute(origen,destino,numPaquetes,horaDespacho,horaLimiteLlegada,sistemaVuelos);
            System.out.println("Solicitud de envio nro: "+ (i+1));
            if(vuelos == null){
                enviosNoProcesados.add(envioActual);
            }
            Utils.imprimirSolucionSolicitudEnvio(sistemaVuelos,vuelos, origen, destino, numPaquetes, horaDespacho);
        }

        System.out.println("La cantidad de rutas no encontradas fue: "+ enviosNoProcesados.size());
    }

    public static List<Vuelo> findRoute(int origen, int destino,int cantPaquetes,LocalDateTime horaDespacho,
                                        LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        initializeVisibilityAndPheromones(sistemaVuelos);

        Ant bestRoute = null;

        double bestRouteLength = Double.MAX_VALUE;

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {
                Arrays.fill(rutaUsada[j], false);
            }
            List<Ant> antRoutes = constructAntRoutes(origen, destino,horaDespacho, sistemaVuelos,cantPaquetes, horaLimiteLlegada);
            updatePheromonesFlights(antRoutes, sistemaVuelos);

            for (Ant route : antRoutes) {
                // Verificar si la ruta encontrada llega al destino deseado
                if (route.getRuta().contains(destino)) {
                    double currentRouteLength = calculateFlightRouteLength(route.getVuelos(), sistemaVuelos);
                    if (currentRouteLength < bestRouteLength) {
                        bestRouteLength = currentRouteLength;
                        bestRoute = new Ant(route);
                    }
                }
            }
            evaporatePheromones();
        }

        if(bestRoute==null){
            return null;
        }else{
            bestRoute.cargarPaquetesEnVuelos(cantPaquetes);
            bestRoute.cargarPaquetesEnAeropuertos(cantPaquetes,sistemaVuelos,horaDespacho);
            return bestRoute.getVuelos();
        }

    }
    private static void initializeVisibilityAndPheromones(SistemaVuelos sistemaVuelos) {
        for (int i = 0; i < SistemaVuelos.NUM_AEROPUERTOS; i++) {
            for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {
                visibility[i][j] = 1.0 / sistemaVuelos.getVuelos(i, j).size();
                pheromones[i][j] = INITIAL_PHEROMONE;
            }
        }
    }

    private static Vuelo seleccionarSiguienteVueloMejorado(int origen, int destino, List<Vuelo> vuelosPosibles, int cantPaquetes, LocalDateTime horaActual, LocalDateTime horaLimiteLlegada) {
        List<Vuelo> candidatosValidos = vuelosPosibles.stream()
                .filter(v -> v.getHoraSalida().isAfter(horaActual) && v.getCapacidadDisponible() >= cantPaquetes && v.getHoraLlegada().isBefore(horaLimiteLlegada))
                .collect(Collectors.toList());

        if (candidatosValidos.isEmpty()) return null;

        double totalPeso = 0;
        Map<Vuelo, Double> vueloProbabilidades = new HashMap<>();
        for (Vuelo v : candidatosValidos) {
            double pheromoneLevel = pheromones[origen][v.getDestino()];
            double heuristic = 1.0 / v.getDuracion(); // Simplificando la heurística aquí
            double probabilidad = Math.pow(pheromoneLevel, ALPHA) * Math.pow(heuristic, BETA);
            vueloProbabilidades.put(v, probabilidad);
            totalPeso += probabilidad;
        }

        // Selección probabilística del vuelo
        double r = new Random().nextDouble() * totalPeso;
        double suma = 0;
        for (Map.Entry<Vuelo, Double> entry : vueloProbabilidades.entrySet()) {
            suma += entry.getValue();
            if (suma >= r) return entry.getKey();
        }

        return null; // No debería llegar aquí
    }


    private static List<Ant> constructAntRoutes(int origen, int destino, LocalDateTime horaDespacho,
                                                SistemaVuelos sistemaVuelos,int cantPaquetes, LocalDateTime horaLimiteLlegada) {
        List<Ant> antRoutes = new ArrayList<>();

        for (int i = 0; i < NUM_ANTS; i++) {
            Ant hormiga = new Ant(origen);

            while (!hormiga.rutaCompleta(destino)) {
                //Aca seleccionamos un vuelo que va a la ciudad destino esperada
                Vuelo siguienteVuelo = seleccionarSiguienteVuelo(origen, hormiga.getCurrent(), destino, sistemaVuelos,
                        hormiga.getVueloActual(),cantPaquetes,hormiga.getRuta(),horaDespacho,horaLimiteLlegada);
                if (siguienteVuelo == null) {
                    break; // No hay más ciudades disponibles para visitar
                }else{
                    rutaUsada[origen][siguienteVuelo.getDestino()] = true;
                    hormiga.viajar(siguienteVuelo);
                }

            }

            antRoutes.add(hormiga);
        }

        return antRoutes;
    }

    private static Vuelo seleccionarSiguienteVuelo(int origen, int current, int destino, SistemaVuelos sistemaVuelos,
                                                   Vuelo vueloActual,int cantPaquetes,List<Integer> rutaActual,
                                                   LocalDateTime horaDespacho, LocalDateTime horaLimiteLlegada) {
        List<Vuelo> nextCandidates = new ArrayList<>();
        LocalDateTime horaUltimaLlegada;
        if(vueloActual == null){
            horaUltimaLlegada = horaDespacho;
        }else{
            horaUltimaLlegada = vueloActual.getHoraLlegada();
        }

        for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {
            if (j != current && !sistemaVuelos.getVuelos(current, j).isEmpty() && !rutaActual.contains(j)) {
                List<Vuelo> vuelos = sistemaVuelos.getVuelos(current,j);
                //TODO
                //REVISAR QUE SE CARGUE EL PRIMER VUELO DISPONIBLE, NO TODOS LOS DISPONIBLES
                //LOS VUELOS DEBEN ESTAR ORDENADOS POR HORA DE LLEGADA

                for(int k=0;k<vuelos.size();k++){
                    // Verificamos que el aeropuerto destino tenga disponibilidad
                    if(horaUltimaLlegada.isBefore(vuelos.get(k).getHoraSalida()) &&
                            vuelos.get(k).getCapacidadDisponible() >= cantPaquetes &&
                            vuelos.get(k).getHoraLlegada().isBefore(horaLimiteLlegada) &&
                            vueloPermiteAlmacenamientoAeropuerto(vuelos.get(k),sistemaVuelos,cantPaquetes,horaUltimaLlegada)){
                        nextCandidates.add(vuelos.get(k));
                        // Probar con y sin break
                        break;
                    }
                }
            }
        }
        if (nextCandidates.isEmpty()) {
            // No hay vuelos disponibles en el mismo día, terminar la búsqueda
            return null;
        }

//        double totalPeso = 0;
//        Map<Vuelo, Double> vueloProbabilidades = new HashMap<>();
//        for (Vuelo v : nextCandidates) {
//            double pheromoneLevel = pheromones[origen][v.getDestino()];
//            double heuristic = 1.0 / v.getDuracion(); // Simplificando la heurística aquí
//            double probabilidad = Math.pow(pheromoneLevel, ALPHA) * Math.pow(heuristic, BETA);
//            vueloProbabilidades.put(v, probabilidad);
//            totalPeso += probabilidad;
//        }
//
//        // Selección probabilística del vuelo
//        double r = new Random().nextDouble() * totalPeso;
//        double suma = 0;
//        for (Map.Entry<Vuelo, Double> entry : vueloProbabilidades.entrySet()) {
//            suma += entry.getValue();
//            if (suma >= r) return entry.getKey();
//        }
//
//        return null; // No debería llegar aquí


        double[] probabilities = calculateProbabilitiesVuelo(current, nextCandidates);
        return selectNextFlight(probabilities, nextCandidates);
    }


    private static boolean vueloPermiteAlmacenamientoAeropuerto(Vuelo vueloSeleccionado, SistemaVuelos sistemaVuelos,
                                                                int cantPaquetes,LocalDateTime horaUltimaLlegada){

        int origenVuelo = vueloSeleccionado.getOrigen();
        Aeropuerto aeropuertoOrigen = sistemaVuelos.getAeropuertos().get(origenVuelo);
        LocalDateTime horaSalidaVuelo = vueloSeleccionado.getHoraSalida();
        return aeropuertoOrigen.verificarDisponibilidadAlmacenamiento(horaUltimaLlegada,horaSalidaVuelo,cantPaquetes);

    }

    private static int seleccionarSiguienteCiudad(int current, int destino, SistemaVuelos sistemaVuelos, List<Integer> ruta) {
        List<Integer> nextCandidates = new ArrayList<>();
        for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {

            if (j != current && !sistemaVuelos.getVuelos(current, j).isEmpty()) {
                nextCandidates.add(j);
            }
        }
        if (nextCandidates.isEmpty()) {
            // No hay vuelos disponibles en el mismo día, terminar la búsqueda
            return -1;
        }
        double[] probabilities = calculateProbabilities(current, nextCandidates);
        return selectNextAirport(probabilities, nextCandidates);
    }

    private static int selectNextAirport(double[] probabilities, List<Integer> candidates) {
        double random = new Random().nextDouble();
        double cumulativeProbability = 0.0;

        for (int i = 0; i < probabilities.length; i++) {
            cumulativeProbability += probabilities[i];
            if (random < cumulativeProbability) {
                return candidates.get(i);
            }
        }

        return candidates.getLast();
    }

    private static Vuelo selectNextFlight(double[] probabilities, List<Vuelo> candidates) {
        double random = new Random().nextDouble();
        double cumulativeProbability = 0.0;

        for (int i = 0; i < probabilities.length; i++) {
            cumulativeProbability += probabilities[i];
            if (random < cumulativeProbability) {
                return candidates.get(i);
            }
        }

        return candidates.getLast();
    }

    private static double[] calculateProbabilities(int current, List<Integer> candidates) {
        double[] probabilities = new double[candidates.size()];
        double total = 0;

        for (int i = 0; i < candidates.size(); i++) {
            probabilities[i] = Math.pow(pheromones[current][candidates.get(i)], ALPHA)
                    * Math.pow(visibility[current][candidates.get(i)], BETA);
            total += probabilities[i];
        }

        for (int i = 0; i < candidates.size(); i++) {
            probabilities[i] /= total;
        }

        return probabilities;
    }

    private static double[] calculateProbabilitiesVuelo(int current, List<Vuelo> candidates) {
        double[] probabilities = new double[candidates.size()];
        double total = 0;

        for (int i = 0; i < candidates.size(); i++) {
            probabilities[i] = Math.pow(pheromones[current][candidates.get(i).getDestino()], ALPHA)
                    * Math.pow(visibility[current][candidates.get(i).getDestino()], BETA);
            total += probabilities[i];
        }

        for (int i = 0; i < candidates.size(); i++) {
            probabilities[i] /= total;
        }
        return probabilities;
    }

    //TODO: adaptar al nuevo calculate RoutLength
    private static void updatePheromones(List<Ant> antRoutes, SistemaVuelos sistemaVuelos) {
        for (Ant route : antRoutes) {
            List<Integer> routeInteger = route.getRuta();
            double routeLength = calculateRouteLength(routeInteger, sistemaVuelos);
            double pheromoneDelta = Q / routeLength;
            for (int i = 0; i < routeInteger.size() - 1; i++) {
                int current = routeInteger.get(i);
                int next = routeInteger.get(i + 1);
                pheromones[current][next] += pheromoneDelta;
                pheromones[next][current] += pheromoneDelta; // Considerar también el camino de regreso
            }
        }
    }

    private static void updatePheromonesFlights(List<Ant> antRoutes, SistemaVuelos sistemaVuelos) {
        for (Ant route : antRoutes) {
            List<Vuelo> flightRoute = route.getVuelos();
            double routeLength = calculateFlightRouteLength(flightRoute, sistemaVuelos);
            double pheromoneDelta = Q / routeLength;
            for (int i = 0; i < flightRoute.size() - 1; i++) {
                Vuelo currentFlight = flightRoute.get(i);
                int origin = currentFlight.getOrigen();
                int destination = currentFlight.getDestino();
                pheromones[origin][destination] += pheromoneDelta;
                //pheromones[destination][origin] += pheromoneDelta; // Considerar también el camino de regreso
            }
        }
    }

    private static void evaporatePheromones() {
        for (int i = 0; i < SistemaVuelos.NUM_AEROPUERTOS; i++) {
            for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {
                pheromones[i][j] *= (1 - RHO);
            }
        }
    }

    private static double calculateFlightRouteLength(List<Vuelo> route, SistemaVuelos sistemaVuelos) {
        double length = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            Vuelo vueloActual = route.get(i);
            length += vueloActual.getDuracion();
        }
        return length;
    }

    private static double calculateRouteLength(List<Integer> route, SistemaVuelos sistemaVuelos) {
        double length = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            int current = route.get(i);
            int next = route.get(i + 1);
            if (!sistemaVuelos.getVuelos(current, next).isEmpty()) {
                length += sistemaVuelos.getVuelos(current, next).get(0).getDuracion(); // Tomar el primer vuelo disponible
            } else {
                // Si no hay vuelo directo, agregar penalización
                length += 10000; // Penalización alta para evitar este camino
            }
        }
        return length;
    }
}
