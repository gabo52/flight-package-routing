package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.algorithm.BuscadorRutas;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class ACO implements BuscadorRutas {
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

    @Override
    public List<Vuelo> buscarRuta(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho,
                                  LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        if (origen == destino) {
            return null;
        }
        initialize(sistemaVuelos);

        // Se parte del vuelo directo que llega antes: las hormigas solo lo cambian si encuentran algo mejor
        Ant bestRoute = null;
        double bestRouteLength = Double.MAX_VALUE;
        for (Vuelo vuelo : sistemaVuelos.getVuelos(origen - 1, destino - 1)) {
            if (sistemaVuelos.admite(vuelo, destino, horaDespacho, cantPaquetes, horaLimiteLlegada)) {
                bestRoute = new Ant(origen);
                bestRoute.viajar(vuelo);
                bestRouteLength = minutosHastaLlegar(bestRoute, horaDespacho);
                break;
            }
        }

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            adjustParameters(i, bestRouteLength);
            List<Ant> antRoutes = constructAntRoutes(origen, destino, horaDespacho, sistemaVuelos, cantPaquetes, horaLimiteLlegada);
            // Las que no llegan al destino no dejan rastro
            antRoutes.removeIf(route -> !route.rutaCompleta(destino));
            updatePheromonesFlights(antRoutes, horaDespacho);

            for (Ant route : antRoutes) {
                double currentRouteLength = minutosHastaLlegar(route, horaDespacho);
                if (currentRouteLength < bestRouteLength) {
                    bestRouteLength = currentRouteLength;
                    bestRoute = new Ant(route);
                }
            }
            evaporatePheromones();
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
        // En una escala, el siguiente vuelo debe salir después de llegar a ella
        LocalDateTime horaUltimaLlegada = (vueloActual == null) ? horaDespacho : vueloActual.getHoraLlegada();

        List<Vuelo> nextCandidates = new ArrayList<>();

        for (int j = 1; j <= SistemaVuelos.NUM_AEROPUERTOS; j++) {
            if (j != current && !sistemaVuelos.getVuelos(current - 1, j - 1).isEmpty() && !rutaActual.contains(j)) {
                List<Vuelo> vuelos = sistemaVuelos.getVuelos(current - 1, j - 1);
                for (Vuelo vuelo : vuelos) {
                    if (sistemaVuelos.admite(vuelo, destino, horaUltimaLlegada, cantPaquetes, horaLimiteLlegada)) {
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

    private static void updatePheromonesFlights(List<Ant> antRoutes, LocalDateTime horaDespacho) {
        for (Ant route : antRoutes) {
            List<Vuelo> flightRoute = route.getVuelos();
            double routeLength = minutosHastaLlegar(route, horaDespacho);
            double pheromoneDelta = Q / routeLength;
            for (int i = 0; i < flightRoute.size(); i++) {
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

    private static double minutosHastaLlegar(Ant route, LocalDateTime horaDespacho) {
        return Duration.between(horaDespacho, route.getVueloActual().getHoraLlegada()).toMinutes();
    }
}
