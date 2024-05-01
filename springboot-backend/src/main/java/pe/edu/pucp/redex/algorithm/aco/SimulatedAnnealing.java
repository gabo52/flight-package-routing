package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimulatedAnnealing {
    private static final double INITIAL_TEMPERATURE = 1000;
    private static final double COOLING_RATE = 0.003;
    private static final int NUM_ITERATIONS = 1000;

    public static void procesarEnvios(SistemaVuelos sistemaVuelos, List<Envio> envios){
        int NROENVIOSPROCESADOS = 476;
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

        for (int i = 0; i < NUM_ITERATIONS; i++) {
            List<Vuelo> newRoute = generateNeighborRoute(currentRoute, sistemaVuelos, cantPaquetes, horaDespacho, horaLimiteLlegada);
            double newRouteLength = calculateRouteLength(newRoute);

            double delta = newRouteLength - currentRouteLength;

            if (delta < 0 || Math.exp(-delta / temperature) > Math.random()) {
                currentRoute = newRoute;
                currentRouteLength = newRouteLength;

                if (currentRouteLength < bestRouteLength) {
                    bestRoute = new ArrayList<>(currentRoute);
                    bestRouteLength = currentRouteLength;
                }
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
        // Generate a neighbor route by randomly selecting a flight and replacing it with a new one
        List<Vuelo> neighborRoute = new ArrayList<>(currentRoute);
        int indexToReplace = new Random().nextInt(currentRoute.size());
        Vuelo flightToReplace = currentRoute.get(indexToReplace);
        int originCity = flightToReplace.getOrigen();
        int destinationCity = flightToReplace.getDestino();

        List<Vuelo> availableFlights = getAvailableFlights(originCity, destinationCity, sistemaVuelos, cantPaquetes,
                flightToReplace.getHoraSalida(), horaLimiteLlegada);

        if (!availableFlights.isEmpty()) {
            Vuelo newFlight = availableFlights.get(new Random().nextInt(availableFlights.size()));
            neighborRoute.set(indexToReplace, newFlight);
        }

        return neighborRoute;
    }

    private static List<Vuelo> getAvailableFlights(int origin, int destination, SistemaVuelos sistemaVuelos,
                                                   int cantPaquetes, LocalDateTime currentTime, LocalDateTime deadline) {
        List<Vuelo> availableFlights = new ArrayList<>();

        for (Vuelo flight : sistemaVuelos.getVuelos(origin, destination)) {
            if (flight.getHoraSalida().isAfter(currentTime) && flight.getHoraLlegada().isBefore(deadline) &&
                    flight.getCapacidadDisponible() >= cantPaquetes &&
                    vueloPermiteAlmacenamientoAeropuerto(flight, sistemaVuelos, cantPaquetes, currentTime)) {
                availableFlights.add(flight);
            }
        }

        return availableFlights;
    }

    private static boolean vueloPermiteAlmacenamientoAeropuerto(Vuelo vueloSeleccionado, SistemaVuelos sistemaVuelos,
                                                                int cantPaquetes, LocalDateTime currentTime) {
        int originAirport = vueloSeleccionado.getOrigen();
        int destinationAirport = vueloSeleccionado.getDestino();
        Aeropuerto origin = sistemaVuelos.getAeropuerto(originAirport);
        Aeropuerto destination = sistemaVuelos.getAeropuerto(destinationAirport);

        if (origin == null || destination == null) {
            return false;
        }

        return origin.getPesoDisponible(currentTime) >= cantPaquetes && destination.getPesoDisponible(currentTime) >= cantPaquetes;
    }

    private static double calculateRouteLength(List<Vuelo> route) {
        double totalLength = 0;
        for (Vuelo flight : route) {
            totalLength += flight.getDistancia();
        }
        return totalLength;
    }
}
