package pe.edu.pucp.redex.algorithm.simulatedAnnealing;

import pe.edu.pucp.redex.algorithm.aco.Utils;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimulatedAnnealing {
    private static final double INITIAL_TEMPERATURE = 10000; // Ajuste en la temperatura inicial
    private static final double COOLING_RATE = 0.0001; // Ajuste en la tasa de enfriamiento
    private static final int NUM_ITERATIONS = 10000;

    public static void procesarEnvios(SistemaVuelos sistemaVuelos, List<Envio> envios){
        int NROENVIOSPROCESADOS = 3;
        if(envios == null){
            System.out.println("Envios no cargados");
            return;
        }
        System.out.println("============================================================");
        List<Integer> enviosNoProcesados = new ArrayList<>();

        for(int i=0; i<NROENVIOSPROCESADOS && i<envios.size();i ++){
            Envio envioActual = envios.get(i);
            int origen = envioActual.getAeropuertoOrigen().getIdAeropuerto() -1;
            int destino = envioActual.getAeropuertoDestino().getIdAeropuerto() -1;
            int numPaquetes = envioActual.getNumeroPaquetes();
            LocalDateTime horaLimiteLlegada = envioActual.getHoraEstimadaLlegada();
            LocalDateTime horaDespacho = envioActual.getHoraRealSalidaOrigen();
            List<Vuelo> vuelos = SimulatedAnnealing.findRoute(origen,destino,numPaquetes,horaDespacho,horaLimiteLlegada,sistemaVuelos);
            System.out.println("Solicitud de envio nro: "+ (i+1));
            if(vuelos == null){
                enviosNoProcesados.add(i);
            }
            Utils.imprimirSolucionSolicitudEnvio(sistemaVuelos,vuelos, origen, destino, numPaquetes, horaDespacho);
        }

        for(int i=0; i<enviosNoProcesados.size();i++){
            System.out.println(enviosNoProcesados.get(i));
        }
    }

    public static List<Vuelo> findRoute(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho,
                                        LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        List<Vuelo> bestRoute = null;
        double bestRouteLength = Double.MAX_VALUE;

        List<Vuelo> currentRoute = generateInitialRoute(origen, destino, horaDespacho, horaLimiteLlegada, sistemaVuelos, cantPaquetes);
        double currentRouteLength = calculateRouteLength(currentRoute);

        double temperature = INITIAL_TEMPERATURE;
        int noImprovementCount = 0; // Contador de iteraciones sin mejora

        for (int i = 0; i < NUM_ITERATIONS && noImprovementCount < 1000; i++) { // Agregar condición de parada adicional
            List<Vuelo> newRoute = generateNeighborRoute(currentRoute, sistemaVuelos, cantPaquetes, horaDespacho, horaLimiteLlegada);
            double newRouteLength = calculateRouteLength(newRoute);

            double delta = newRouteLength - currentRouteLength;

            if (delta < 0 || Math.exp(-delta / temperature) > Math.random()) {
                currentRoute = newRoute;
                currentRouteLength = newRouteLength;
                noImprovementCount = 0; // Reiniciar el contador si se encuentra una mejora

                if (currentRouteLength < bestRouteLength) {
                    bestRoute = new ArrayList<>(currentRoute);
                    bestRouteLength = currentRouteLength;
                }
            } else {
                noImprovementCount++; // Incrementar el contador si no hay mejora
            }

            temperature *= 1 - COOLING_RATE;
        }

        return bestRoute;
    }

    private static List<Vuelo> generateInitialRoute(int origen, int destino, LocalDateTime horaDespacho,
                                                    LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos, int cantPaquetes) {
        // Generate a random initial route
        List<Vuelo> initialRoute = new ArrayList<>();
        LocalDateTime currentTime = horaDespacho;
        int currentCity = origen;

        while (currentCity != destino && currentTime.isBefore(horaLimiteLlegada)) {
            List<Vuelo> availableFlights = getAvailableFlights(currentCity, destino, sistemaVuelos, cantPaquetes, currentTime, horaLimiteLlegada);
            if (availableFlights.isEmpty()) break;

            Vuelo selectedFlight = availableFlights.get(new Random().nextInt(availableFlights.size()));
            initialRoute.add(selectedFlight);

            currentTime = selectedFlight.getHoraLlegada();
            currentCity = selectedFlight.getDestino();
        }

        return initialRoute;
    }

    private static List<Vuelo> generateNeighborRoute(List<Vuelo> currentRoute, SistemaVuelos sistemaVuelos,
                                                     int cantPaquetes, LocalDateTime horaDespacho, LocalDateTime horaLimiteLlegada) {
        // Verificar si la lista currentRoute está vacía antes de intentar obtener un vuelo de ella
        if (currentRoute.isEmpty()) {
            return new ArrayList<>(); // Devolver una lista vacía si currentRoute está vacía
        }

        // Generar un índice aleatorio para seleccionar un vuelo a reemplazar
        int indexToReplace = new Random().nextInt(currentRoute.size());
        Vuelo vueloToReplace = currentRoute.get(indexToReplace);

        // Seleccionar un vuelo aleatorio diferente al vuelo a reemplazar
        int indexReplacement;
        do {
            // Pasamos los parámetros origen y destino al método getVuelos()
            indexReplacement = new Random().nextInt(sistemaVuelos.getVuelos(vueloToReplace.getOrigen(), vueloToReplace.getDestino()).size());
        } while (indexReplacement == indexToReplace);

        // Reemplazar el vuelo en la ruta actual con el vuelo seleccionado
        List<Vuelo> newRoute = new ArrayList<>(currentRoute);
        // Corregimos el método getVuelos() para que reciba origen y destino
        newRoute.set(indexToReplace, sistemaVuelos.getVuelos(vueloToReplace.getOrigen(), vueloToReplace.getDestino()).get(indexReplacement));

        return newRoute;
    }

    private static List<Vuelo> getAvailableFlights(int origin, int destination, SistemaVuelos sistemaVuelos,
                                                   int cantPaquetes, LocalDateTime currentTime, LocalDateTime deadline) {
        List<Vuelo> availableFlights = new ArrayList<>();

        for (Vuelo flight : sistemaVuelos.getVuelos(origin, destination)) {
            if (flight.getHoraSalida().isAfter(currentTime) && flight.getHoraLlegada().isBefore(deadline) &&
                    flight.getCapacidadDisponible() >= cantPaquetes) {
                availableFlights.add(flight);
            }
        }

        return availableFlights;
    }


    private static double calculateRouteLength(List<Vuelo> route) {
        double totalLength = 0;
        for (Vuelo flight : route) {
            long minutes = Duration.between(flight.getHoraSalida(), flight.getHoraLlegada()).toMinutes();
            totalLength += minutes;
        }
        return totalLength;
    }
}
