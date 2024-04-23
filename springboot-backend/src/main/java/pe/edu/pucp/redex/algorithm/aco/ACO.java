package pe.edu.pucp.redex.algorithm.aco;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ACO {
    private static final int MAX_ITERATIONS = 10;
    private static final int NUM_ANTS = 10;
    private static final double ALPHA = 1.0; // Importancia de la feromona
    private static final double BETA = 2.0; // Importancia de la visibilidad
    private static final double RHO = 0.5; // Tasa de evaporación de feromonas
    private static final double Q = 500; // Cantidad de feromonas depositadas por cada hormiga
    private static final double INITIAL_PHEROMONE = 0.1; // Nivel inicial de feromona
    private static final double[][] visibility = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];
    private static double[][] pheromones = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];

    public static List<Integer> findRoute(int origen, int destino, SistemaVuelos sistemaVuelos) {
        initializeVisibilityAndPheromones(sistemaVuelos);

        List<Integer> bestRoute = null;
        double bestRouteLength = Double.MAX_VALUE;

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            List<List<Integer>> antRoutes = constructAntRoutes(origen, destino, sistemaVuelos);
            updatePheromones(antRoutes, sistemaVuelos);

            for (List<Integer> route : antRoutes) {
                // Verificar si la ruta encontrada llega al destino deseado
                if (route.contains(destino)) {
                    double currentRouteLength = calculateRouteLength(route, sistemaVuelos);
                    if (currentRouteLength < bestRouteLength) {
                        bestRouteLength = currentRouteLength;
                        bestRoute = new ArrayList<>(route);
                    }
                }
            }

            evaporatePheromones();
        }

        return bestRoute;
    }
    private static void initializeVisibilityAndPheromones(SistemaVuelos sistemaVuelos) {
        for (int i = 0; i < SistemaVuelos.NUM_AEROPUERTOS; i++) {
            for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {
                visibility[i][j] = 1.0 / sistemaVuelos.getVuelos(i, j).size();
                pheromones[i][j] = INITIAL_PHEROMONE;
            }
        }
    }

    private static List<List<Integer>> constructAntRoutes(int origen, int destino, SistemaVuelos sistemaVuelos) {
        List<List<Integer>> antRoutes = new ArrayList<>();

        for (int i = 0; i < NUM_ANTS; i++) {
            List<Integer> route = new ArrayList<>();
            route.add(origen);
            int current = origen;

            while (current != destino) {
                List<Integer> nextCandidates = new ArrayList<>();
                for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {
                    if (j != current && sistemaVuelos.getVuelos(current, j).size() > 0 && isSameDay(sistemaVuelos, route, j)) {
                        nextCandidates.add(j);
                    }
                }

                if (nextCandidates.isEmpty()) {
                    // No hay vuelos disponibles en el mismo día, terminar la búsqueda
                    break;
                }

                double[] probabilities = calculateProbabilities(current, nextCandidates);
                int next = selectNextAirport(probabilities, nextCandidates);

                route.add(next);
                current = next;

                // Si llegamos al destino, terminamos la búsqueda
                if (current == destino) {
                    break;
                }
            }

            antRoutes.add(route);
        }

        return antRoutes;
    }

    private static boolean isSameDay(SistemaVuelos sistemaVuelos, List<Integer> route, int nextAirport) {
        if (route.isEmpty()) {
            // No se ha realizado ninguna escala aún
            return true;
        }

        int lastAirport = route.get(route.size() - 1);
        // Verificar si hay vuelos directos desde el último aeropuerto hasta el siguiente
        if (!sistemaVuelos.getVuelos(lastAirport, nextAirport).isEmpty()) {
            return true;
        }

        // Verificar si hay vuelos de conexión desde el último aeropuerto hasta el siguiente
        for (Integer intermediateAirport : route) {
            if (!sistemaVuelos.getVuelos(intermediateAirport, nextAirport).isEmpty()) {
                return true;
            }
        }

        // No hay vuelos disponibles en el mismo día
        return false;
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

    private static int selectNextAirport(double[] probabilities, List<Integer> candidates) {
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

    private static void updatePheromones(List<List<Integer>> antRoutes, SistemaVuelos sistemaVuelos) {
        for (List<Integer> route : antRoutes) {
            double routeLength = calculateRouteLength(route, sistemaVuelos);
            double pheromoneDelta = Q / routeLength;
            for (int i = 0; i < route.size() - 1; i++) {
                int current = route.get(i);
                int next = route.get(i + 1);
                pheromones[current][next] += pheromoneDelta;
                pheromones[next][current] += pheromoneDelta; // Considerar también el camino de regreso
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

    private static double calculateRouteLength(List<Integer> route, SistemaVuelos sistemaVuelos) {
        double length = 0;
        for (int i = 0; i < route.size() - 1; i++) {
            int current = route.get(i);
            int next = route.get(i + 1);
            if (sistemaVuelos.getVuelos(current, next).size() > 0) {
                length += sistemaVuelos.getVuelos(current, next).get(0).getDuracion(); // Tomar el primer vuelo disponible
            } else {
                // Si no hay vuelo directo, agregar penalización
                length += 10000; // Penalización alta para evitar este camino
            }
        }
        return length;
    }
}
