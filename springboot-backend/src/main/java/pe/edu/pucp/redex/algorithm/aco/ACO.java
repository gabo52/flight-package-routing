package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ACO {
    private static int NROENVIOSPROCESADOS = 476;
    private static final int MAX_ITERATIONS = 10;
    private static final int NUM_ANTS = 10;
    private static final double ALPHA_INITIAL = 1;
    private static final double BETA_INITIAL = 1;
    private static final double RHO_INITIAL = 0.5;
    private static final double Q = 500; // Cantidad de feromonas depositadas por cada hormiga
    private static final double INITIAL_PHEROMONE = 0.1; // Nivel inicial de feromona
    private static double[][] visibility;
    private static double[][] pheromones;
    private static boolean[][] rutaUsada;
    private static double ALPHA = ALPHA_INITIAL;
    private static double BETA = BETA_INITIAL;
    private static double RHO = RHO_INITIAL;

    private static void initialize(SistemaVuelos sistemaVuelos) {
        int numAeropuertos = SistemaVuelos.NUM_AEROPUERTOS;
        visibility = new double[numAeropuertos][numAeropuertos];
        pheromones = new double[numAeropuertos][numAeropuertos];
        rutaUsada = new boolean[numAeropuertos][numAeropuertos];

        for (int i = 0; i < numAeropuertos; i++) {
            for (int j = 0; j < numAeropuertos; j++) {
                if (i != j) {
                    List<Vuelo> vuelos = sistemaVuelos.getVuelos(i, j);
                    if (!vuelos.isEmpty()) {
                        double duracionPromedio = vuelos.stream().mapToDouble(Vuelo::getDuracion).average().orElse(Double.MAX_VALUE);
                        visibility[i][j] = 1.0 / duracionPromedio;
                    } else {
                        visibility[i][j] = 0;
                    }
                    pheromones[i][j] = INITIAL_PHEROMONE;
                }
            }
        }
    }

    //IDEA hay que ver la cantidad de vuelos intercontinentales y los del mismo continente
//    public static void procesarEnvios(SistemaVuelos sistemaVuelos, List<Envio> envios){
//
//        if(envios == null){
//            System.out.println("Envios no cargados");
//            return;
//        }
//        System.out.println("============================================================");
//        List<Envio> enviosNoProcesados = new ArrayList<>();
//        List<Integer> indexEnviosNoProcesados = new ArrayList<>();
//        for(int i=0; i<NROENVIOSPROCESADOS && i<envios.size();i++){
//            Envio envioActual = envios.get(i);
//            int origen = envioActual.getAeropuertoOrigen().getIdAeropuerto();
//            int destino = envioActual.getAeropuertoDestino().getIdAeropuerto();
//            int numPaquetes = envioActual.getNumeroPaquetes();
//            LocalDateTime horaLimiteLlegada = envioActual.getHoraMaximaLlegada();
//            LocalDateTime horaDespacho = envioActual.getHoraRealSalidaOrigen();
//            List<Vuelo> vuelos = ACO.findRoute(origen,destino,numPaquetes,horaDespacho,horaLimiteLlegada,sistemaVuelos);
//            System.out.println("Solicitud de envio nro: "+ (i+1));
//            if(vuelos == null){
//                enviosNoProcesados.add(envioActual);
//                indexEnviosNoProcesados.add(i);
//            }
//            Utils.imprimirSolucionSolicitudEnvio(sistemaVuelos,vuelos, origen, destino, numPaquetes, horaDespacho);
//        }
//        System.out.println("La cantidad de rutas no encontradas fue: "+ enviosNoProcesados.size());
//        for(int indexNoEnviado: indexEnviosNoProcesados){
//            System.out.println(indexNoEnviado);
//        }
//    }


    public static Envio procesarEnvio(Envio envioActual, SistemaVuelos sistemaVuelos){

        int origen = envioActual.getAeropuertoOrigen().getIdAeropuerto();
        int destino = envioActual.getAeropuertoDestino().getIdAeropuerto();
        int numPaquetes = envioActual.getNumeroPaquetes();
        LocalDateTime horaLimiteLlegada = envioActual.getHoraMaximaLlegada();
        LocalDateTime horaDespacho = envioActual.getHoraRealSalidaOrigen();


        List<Vuelo> vuelos = ACO.findRoute(origen,destino,numPaquetes,horaDespacho,horaLimiteLlegada,sistemaVuelos);

        if(vuelos != null){
            envioActual.setVuelos(vuelos);
            envioActual.setEstado("Planificado");
            LocalDateTime ultimaHoraLlegada = envioActual.actualizarHoraRealLlegadaUltimoVuelo();
            for (Paquete paquete : envioActual.getPaquetes()) {
                paquete.setEstado("Planificado");
                paquete.setVuelos(vuelos);
                paquete.setHoraRealLlegadaDestino(ultimaHoraLlegada);
            }
        }else{
            procesoEnvioPaquetesIndividuales(envioActual,sistemaVuelos,origen,destino,numPaquetes,horaDespacho,horaLimiteLlegada);
        }
        return envioActual;
    }

    private static void procesoEnvioPaquetesIndividuales(Envio envioActual, SistemaVuelos sistemaVuelos, int origen, int destino, int numPaquetes, LocalDateTime horaDespacho, LocalDateTime horaLimiteLlegada) {
        boolean rechazado = false;
        for (int i = 0; i < numPaquetes; i++) {
            Paquete paquete = envioActual.getPaquetes().get(i);
            if (!rechazado) {
                List<Vuelo> vuelosPaquete = findRoute(origen, destino, 1, horaDespacho, horaLimiteLlegada, sistemaVuelos);
                if (vuelosPaquete == null) {
                    rechazado = true;
                    paquete.setEstado("Rechazado");
                    System.out.println("Paquete rechazado");
                } else {
                    paquete.setVuelos(vuelosPaquete);
                    paquete.setEstado("Planificado");
                }
            } else {
                paquete.setEstado("Rechazado");
            }
        }

        envioActual.setEstado(rechazado ? "Rechazado" : "Planificado");
    }

    private static void adjustParameters(int iteration, double bestRouteLength) {
        ALPHA = ALPHA_INITIAL + (0.3 * iteration / MAX_ITERATIONS);
        BETA = BETA_INITIAL + (0.5 * iteration / MAX_ITERATIONS);
        RHO = Math.max(RHO_INITIAL - (0.2 * iteration / MAX_ITERATIONS), 0.1);

        if (iteration > 0 && bestRouteLength < Double.MAX_VALUE) {
            double improvementFactor = bestRouteLength / (iteration + 1);
            ALPHA = Math.min(ALPHA + improvementFactor, 2.0);
            BETA = Math.min(BETA + improvementFactor, 2.0);
            RHO = Math.max(RHO - improvementFactor / 10, 0.05);
        }
    }

    private static Map<String, List<Vuelo>> routeCache = new HashMap<>();

    private static String generateCacheKey(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho, LocalDateTime horaLimiteLlegada) {
        return origen + "-" + destino + "-" + cantPaquetes + "-" + horaDespacho.toString() + "-" + horaLimiteLlegada.toString();
    }

    public static List<Vuelo> findRoute(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho,
                                        LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        initialize(sistemaVuelos);
        String cacheKey = generateCacheKey(origen, destino, cantPaquetes, horaDespacho, horaLimiteLlegada);

        if (routeCache.containsKey(cacheKey)) {
            return routeCache.get(cacheKey);
        }

        Ant bestRoute = null;
        double bestRouteLength = Double.MAX_VALUE;

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            adjustParameters(i, bestRouteLength);
            List<Ant> antRoutes = constructAntRoutes(origen, destino, horaDespacho, sistemaVuelos, cantPaquetes, horaLimiteLlegada);
            updatePheromonesFlights(antRoutes, sistemaVuelos);

            for (Ant route : antRoutes) {
                if (route.getRuta().contains(destino)) {
                    double currentRouteLength = calculateFlightRouteLength(route.getVuelos());
                    if (currentRouteLength < bestRouteLength) {
                        bestRouteLength = currentRouteLength;
                        bestRoute = new Ant(route);
                    }
                }
            }
            evaporatePheromones();
        }

        if (bestRoute != null) {
            // Cargar los paquetes en los vuelos y aeropuertos antes de almacenar en el caché
            bestRoute.cargarPaquetesEnVuelos(cantPaquetes);
            bestRoute.cargarPaquetesEnAeropuertos(cantPaquetes, sistemaVuelos, horaDespacho);
            routeCache.put(cacheKey, bestRoute.getVuelos());
        }

        return bestRoute != null ? bestRoute.getVuelos() : null;
    }


    private static void resetRutaUsada() {
        for (int i = 0; i < SistemaVuelos.NUM_AEROPUERTOS; i++) {
            Arrays.fill(rutaUsada[i], false);
        }
    }


    private static List<Ant> constructAntRoutes(int origen, int destino, LocalDateTime horaDespacho,
                                                SistemaVuelos sistemaVuelos,int cantPaquetes, LocalDateTime horaLimiteLlegada) {
        return IntStream.range(0, NUM_ANTS).parallel()
                .mapToObj(i -> {
                    Ant hormiga = new Ant(origen);
                    while (!hormiga.rutaCompleta(destino)) {
                        Vuelo siguienteVuelo = seleccionarSiguienteVuelo(origen, hormiga.getCurrent(), destino, sistemaVuelos, hormiga.getVueloActual(), cantPaquetes, hormiga.getRuta(), horaDespacho, horaLimiteLlegada);
                        if (siguienteVuelo == null) break;
                        rutaUsada[origen - 1][siguienteVuelo.getDestino() - 1] = true;
                        hormiga.viajar(siguienteVuelo);
                    }
                    return hormiga;
                })
                .collect(Collectors.toList());
    }

    private static Vuelo seleccionarSiguienteVuelo(int origen, int current, int destino, SistemaVuelos sistemaVuelos,
                                                   Vuelo vueloActual,int cantPaquetes,List<Integer> rutaActual,
                                                   LocalDateTime horaDespacho, LocalDateTime horaLimiteLlegada) {
        // Priorizar vuelos directos al destino final
        List<Vuelo> directFlights = sistemaVuelos.getVuelos(current - 1, destino - 1);
        if (!directFlights.isEmpty()) {
            for (Vuelo vuelo : directFlights) {
                if (esVueloValido(vuelo, horaDespacho, cantPaquetes, horaLimiteLlegada, sistemaVuelos)) {
                    return vuelo;
                }
            }
        }

        // Si no hay vuelos directos válidos, buscar vuelos alternativos
        List<Vuelo> nextCandidates = new ArrayList<>();
        LocalDateTime horaUltimaLlegada = (vueloActual == null) ? horaDespacho : vueloActual.getHoraLlegada();

        for (int j = 1; j <= SistemaVuelos.NUM_AEROPUERTOS; j++) {
            if (j != current && !sistemaVuelos.getVuelos(current - 1, j - 1).isEmpty() && !rutaActual.contains(j)) {
                List<Vuelo> vuelos = sistemaVuelos.getVuelos(current - 1, j - 1);
                for (Vuelo vuelo : vuelos) {
                    if (esVueloValido(vuelo, horaUltimaLlegada, cantPaquetes, horaLimiteLlegada, sistemaVuelos)) {
                        nextCandidates.add(vuelo);
                        break;
                    }
                }
            }
        }

        if (nextCandidates.isEmpty()) {
            return null;
        }

        double[] probabilities = calculateProbabilitiesVuelo(current, nextCandidates, horaUltimaLlegada);
        return selectNextFlight(probabilities, nextCandidates);
    }

    private static boolean esVueloValido(Vuelo vuelo, LocalDateTime horaUltimaLlegada, int cantPaquetes, LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        return horaUltimaLlegada.isBefore(vuelo.getHoraSalida()) &&
                vuelo.getCapacidadDisponible() >= cantPaquetes &&
                vuelo.getHoraLlegada().isBefore(horaLimiteLlegada) &&
                vueloPermiteAlmacenamientoAeropuerto(vuelo, sistemaVuelos, cantPaquetes, horaUltimaLlegada);
    }


    private static boolean vueloPermiteAlmacenamientoAeropuerto(Vuelo vueloSeleccionado, SistemaVuelos sistemaVuelos,
                                                                int cantPaquetes,LocalDateTime horaUltimaLlegada){
        int origenVuelo = vueloSeleccionado.getOrigen()-1;
        Aeropuerto aeropuertoOrigen = sistemaVuelos.getAeropuertos().get(origenVuelo);
        LocalDateTime horaSalidaVuelo = vueloSeleccionado.getHoraSalida();
        return aeropuertoOrigen.verificarDisponibilidadAlmacenamiento(horaUltimaLlegada,horaSalidaVuelo,cantPaquetes);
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
        return candidates.get(candidates.size() - 1);
    }

    private static double[] calculateProbabilitiesVuelo(int current, List<Vuelo> candidates,LocalDateTime horaUltimaLlegada) {
        double[] probabilities = new double[candidates.size()];
        double total = 0;

        for (int i = 0; i < candidates.size(); i++) {
            LocalDateTime horaLlegada = candidates.get(i).getHoraLlegada();
            long minutosHastaSalida = java.time.Duration.between(horaUltimaLlegada,horaLlegada).toMinutes();
            double factorTiempo = 1.0/(minutosHastaSalida+1);
            probabilities[i] = Math.pow(pheromones[current-1][candidates.get(i).getDestino()-1], ALPHA)
                    * Math.pow(visibility[current-1][candidates.get(i).getDestino()-1], BETA)*factorTiempo;
            total += probabilities[i];
        }

        for (int i = 0; i < candidates.size(); i++) {
            probabilities[i] /= total;
        }
        return probabilities;
    }



    private static void updatePheromonesFlights(List<Ant> antRoutes, SistemaVuelos sistemaVuelos) {
        for (Ant route : antRoutes) {
            List<Vuelo> flightRoute = route.getVuelos();
            double routeLength = calculateFlightRouteLength(flightRoute);
            double pheromoneDelta = Q / routeLength;
            for (int i = 0; i < flightRoute.size() - 1; i++) {
                Vuelo currentFlight = flightRoute.get(i);
                int origin = currentFlight.getOrigen()-1;
                int destination = currentFlight.getDestino()-1;
                pheromones[origin][destination] += pheromoneDelta;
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

    private static double calculateFlightRouteLength(List<Vuelo> route) {
        return route.stream().mapToDouble(Vuelo::getDuracion).sum();
    }
}
