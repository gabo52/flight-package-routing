package pe.edu.pucp.redex.algorithm.SA;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.util.*;

public class SimulatedAnnealing {
    ArrayList<Aeropuerto> airports;
    ArrayList<Vuelo> flights;
    HashMap<String, Aeropuerto> mapaAeropuertos;
    Set<Aeropuerto> conjuntoAbierto;
    Set<Aeropuerto> conjuntoCerrado;
    Map<String, String> padres;
    public SimulatedAnnealing (){
        //Inicializando variables necesarias para el algoritmo
        LectorArchivos lectorArchivos = new LectorArchivos();
        airports = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        flights = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",airports);
        mapaAeropuertos = new HashMap<>();
        for (Aeropuerto aeropuerto : airports) {
            mapaAeropuertos.put(aeropuerto.getCodigo(), aeropuerto);
        }
        conjuntoAbierto = new HashSet<>();
        conjuntoCerrado = new HashSet<>();
        padres = new HashMap<>();
    }

    public List<Vuelo> findOptimalRoute(Aeropuerto origin, Aeropuerto destination, double initialTemperature, double coolingRate) {
        List<Vuelo> currentRoute = initializeRoute(flights, origin, destination);
        List<Vuelo> bestRoute = new ArrayList<>(currentRoute);

        double temperature = initialTemperature;

        while (temperature > 1) {
            List<Vuelo> newRoute = generateNeighborRoute(currentRoute);
            double currentEnergy = calculateEnergy(currentRoute);
            double newEnergy = calculateEnergy(newRoute);

            if (acceptanceProbability(currentEnergy, newEnergy, temperature) > Math.random()) {
                currentRoute = new ArrayList<>(newRoute);
            }

            if (calculateTotalTime(currentRoute) < calculateTotalTime(bestRoute)) {
                bestRoute = new ArrayList<>(currentRoute);
            }

            temperature *= coolingRate;
        }

        return bestRoute;
    }

    private List<Vuelo> initializeRoute(List<Vuelo> flights, Aeropuerto origin, Aeropuerto destination) {
        List<Vuelo> route = new ArrayList<>();
        // Agregar vuelo desde el origen hasta cualquier aeropuerto conectado
        for (Vuelo flight : flights) {
            if (flight.getAeropuertoOrigen().equals(origin)) {
                route.add(flight);
                break;
            }
        }
        // Agregar vuelo desde cualquier aeropuerto conectado hasta el destino
        for (Vuelo flight : flights) {
            if (flight.getAeropuertoDestino().equals(destination)) {
                route.add(flight);
                break;
            }
        }
        return route;
    }

    private double acceptanceProbability(double energy, double newEnergy, double temperature) {
        if (newEnergy < energy) {
            return 1.0;
        }
        return Math.exp((energy - newEnergy) / temperature);
    }

    private List<Vuelo> generateNeighborRoute(List<Vuelo> route) {
        List<Vuelo> newRoute = new ArrayList<>(route);
        int index = (int) (Math.random() * (route.size() - 1)); // Random index to insert a new flight
        Aeropuerto origin = newRoute.get(index).getAeropuertoOrigen();
        Aeropuerto destination = newRoute.get(index + 1).getAeropuertoDestino();
        Aeropuerto newDestination = getRandomDestination(origin, destination);
        for(Vuelo vuelo: flights){
            if(vuelo.getAeropuertoOrigen().getCodigo().equals(origin.getCodigo())
                    && vuelo.getAeropuertoDestino().getCodigo().equals(destination.getCodigo())) {
                newRoute.add(index + 1, vuelo);
                break;
            }
        }
        return newRoute;
    }

    private Aeropuerto getRandomDestination(Aeropuerto origin, Aeropuerto destination) {
        // Obtener un aeropuerto aleatorio que no sea el aeropuerto de origen ni destino
        List<Aeropuerto> potentialDestinations = new ArrayList<>(airports);
        potentialDestinations.remove(origin);
        potentialDestinations.remove(destination);
        return potentialDestinations.get((int) (Math.random() * potentialDestinations.size()));
    }

    private Vuelo getRandomFlight(Aeropuerto origin, Aeropuerto destination) {
        // Seleccionar aleatoriamente un vuelo entre el origen y el destino
        // En una implementación real, podría considerar la disponibilidad de vuelos para la fecha deseada
        // Aquí, simplemente seleccionamos un vuelo aleatorio para ilustrar el concepto
        // Además, podrías implementar lógica adicional para garantizar que el vuelo sea válido (por ejemplo, no circular)
        for(Vuelo vuelo: flights){
            if(vuelo.getAeropuertoOrigen().getCodigo().equals(origin.getCodigo())
                    && vuelo.getAeropuertoDestino().getCodigo().equals(destination.getCodigo())) return vuelo;
        }
        return null;
    }

    private double calculateEnergy(List<Vuelo> route) {
        return calculateTotalTime(route);
    }

    private double calculateTotalTime(List<Vuelo> route) {
        double totalTime = 0.0;
        for (Vuelo flight : route) {
            totalTime += 1; // Sumar los tiempos de vuelo de cada vuelo en la ruta
        }
        return totalTime;
    }
}
