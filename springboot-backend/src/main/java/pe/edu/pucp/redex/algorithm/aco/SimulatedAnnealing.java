package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SimulatedAnnealing {
    private static final double INITIAL_TEMPERATURE = 100;
    private static final double COOLING_RATE = 0.03;
    private static final int NUM_ANTS = 10;
    private static final int MAX_ITERATIONS = 100;

    public static void procesarEnvios(SistemaVuelos sistemaVuelos, List<Envio> envios) {
        int numEnviosProcesados = 476;
        if (envios == null) {
            System.out.println("Envios no cargados");
            return;
        }
        System.out.println("============================================================");
        List<Integer> enviosNoProcesados = new ArrayList<>();

        for (int i = 0; i < numEnviosProcesados && i < envios.size(); i++) {
            Envio envioActual = envios.get(i);
            int origen = envioActual.getAeropuertoOrigen().getIdAeropuerto() - 1;
            int destino = envioActual.getAeropuertoDestino().getIdAeropuerto() - 1;
            int numPaquetes = envioActual.getNumeroPaquetes();
            LocalDateTime horaLimiteLlegada = envioActual.getHoraEstimadaLlegada();
            LocalDateTime horaDespacho = envioActual.getHoraRealSalidaOrigen();
            List<Vuelo> vuelos = SimulatedAnnealing.findRoute(origen, destino, numPaquetes, horaDespacho, horaLimiteLlegada, sistemaVuelos);
            System.out.println("Solicitud de envio nro: " + (i + 1));
            if (vuelos == null) {
                enviosNoProcesados.add(i);
            }
            // Añade la lógica para imprimir la solución de la solicitud de envío usando los vuelos obtenidos.
        }

        for (int i = 0; i < enviosNoProcesados.size(); i++) {
            System.out.println(enviosNoProcesados.get(i));
        }
    }

    public static List<Vuelo> findRoute(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho,
                                        LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        double temperature = INITIAL_TEMPERATURE;
        Ant currentSolution = new Ant(origen);
        currentSolution.generateRandomSolution(destino, sistemaVuelos, cantPaquetes, horaDespacho, horaLimiteLlegada);

        Ant bestSolution = new Ant(currentSolution);
        double bestSolutionCost = currentSolution.calculateCost(sistemaVuelos);

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            List<Ant> neighbors = currentSolution.generateNeighbors(destino, sistemaVuelos, cantPaquetes, horaDespacho, horaLimiteLlegada);
            for (Ant neighbor : neighbors) {
                double neighborCost = neighbor.calculateCost(sistemaVuelos);
                double deltaCost = neighborCost - bestSolutionCost;
                if (deltaCost < 0 || Math.random() < Math.exp(-deltaCost / temperature)) {
                    currentSolution = new Ant(neighbor);
                    bestSolution = new Ant(currentSolution);
                    bestSolutionCost = neighborCost;
                }
            }
            temperature *= 1 - COOLING_RATE;
        }
        return bestSolution.getFlights();
    }
}
