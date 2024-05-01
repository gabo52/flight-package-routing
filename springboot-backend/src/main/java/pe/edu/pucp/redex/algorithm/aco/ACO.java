package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ACO {
    private static final int MAX_ITERATIONS = 100;
    private static final int NUM_ANTS = 50;
    private static final double ALPHA = 1.0; // Importancia de la feromona
    private static final double BETA = 2.0; // Importancia de la visibilidad
    private static final double RHO = 0.5; // Tasa de evaporación de feromonas
    private static final double Q = 500; // Cantidad de feromonas depositadas por cada hormiga
    private static final double INITIAL_PHEROMONE = 0.1; // Nivel inicial de feromona
    private static final double[][] visibility = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];
    private static double[][] pheromones = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];

    public static void procesarEnvios(SistemaVuelos sistemaVuelos, List<Envio> envios){
        int NROENVIOSPROCESADOS = 100;
        if(envios == null){
            System.out.println("Envios no cargados");
            return;
        }
        System.out.println("============================================================");
        List<Boolean> enviosNoProcesados = new ArrayList<>();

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
                enviosNoProcesados.add(envioActual.isInterContinental());
            }
            Utils.imprimirSolucionSolicitudEnvio(sistemaVuelos,vuelos, origen, destino, numPaquetes, horaDespacho);
        }

        for(int i=0; i<enviosNoProcesados.size();i++){
            System.out.println(enviosNoProcesados.get(i));
        }

        System.out.println("La cantidad de rutas no encontradas fue: "+ enviosNoProcesados.size());
    }

    public static List<Vuelo> findRoute(int origen, int destino,int cantPaquetes,LocalDateTime horaDespacho,
                                        LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        initializeVisibilityAndPheromones(sistemaVuelos);

        Ant bestRoute = null;

        double bestRouteLength = Double.MAX_VALUE;

        for (int i = 0; i < MAX_ITERATIONS; i++) {
            //TODO ver la hora de entrega al aeropuerto y la hora de salida del primer vuelo dado que el paquete ocupa espacio
            List<Ant> antRoutes = constructAntRoutes(origen, destino,horaDespacho, sistemaVuelos,cantPaquetes, horaLimiteLlegada);
            updatePheromones(antRoutes, sistemaVuelos);

            for (Ant route : antRoutes) {
                // Verificar si la ruta encontrada llega al destino deseado
                if (route.getRuta().contains(destino)) {
                    double currentRouteLength = calculateRouteLength(route.getRuta(), sistemaVuelos);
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

    private static List<Ant> constructAntRoutes(int origen, int destino, LocalDateTime horaDespacho,
                                                SistemaVuelos sistemaVuelos,int cantPaquetes, LocalDateTime horaLimiteLlegada) {
        List<Ant> antRoutes = new ArrayList<>();

        for (int i = 0; i < NUM_ANTS; i++) {
            Ant hormiga = new Ant(origen);

            while (!hormiga.rutaCompleta(destino)) {
                //Aca seleccionamos un vuelo que va a la ciudad destino esperada
                Vuelo siguienteVuelo = seleccionarSiguienteVuelo(origen, hormiga.getCurrent(), destino, sistemaVuelos,
                        hormiga.getVueloActual(),cantPaquetes,horaDespacho,horaLimiteLlegada);
                if (siguienteVuelo == null) {
                    break; // No hay más ciudades disponibles para visitar
                }
                hormiga.viajar(siguienteVuelo);
            }

            antRoutes.add(hormiga);
        }

        return antRoutes;
    }

    private static Vuelo seleccionarSiguienteVuelo(int origen, int current, int destino, SistemaVuelos sistemaVuelos,
                                                   Vuelo vueloActual,int cantPaquetes,
                                                   LocalDateTime horaDespacho, LocalDateTime horaLimiteLlegada) {
        List<Vuelo> nextCandidates = new ArrayList<>();
        LocalDateTime horaUltimaLlegada;
        if(vueloActual == null){
            horaUltimaLlegada = horaDespacho;
        }else{
            horaUltimaLlegada = vueloActual.getHoraLlegada();
        }

        for (int j = 0; j < SistemaVuelos.NUM_AEROPUERTOS; j++) {
            // TODO no se deben repetir aeropuertos
            //TODO verificar si se debe agregar el is Same Day
            if (j != current && !sistemaVuelos.getVuelos(current, j).isEmpty()) {
                //Buscamos los vuelos disponibles
                List<Vuelo> vuelos = sistemaVuelos.getVuelos(current,j);
                //TODO
                //REVISAR QUE SE CARGUE EL PRIMER VUELO DISPONIBLE, NO TODOS LOS DISPONIBLES
                //LOS VUELOS DEBEN ESTAR ORDENADOS POR HORA DE LLEGADA

                for(int k=0;k<vuelos.size();k++){
                    // Verificamos que el aeropuerto destino tenga disponibilidad
                    if(horaUltimaLlegada.isBefore(vuelos.get(k).getHoraSalida()) &&
                            vuelos.get(k).getCapacidadDisponible() >= cantPaquetes &&
                            vuelos.get(k).getHoraLlegada().isBefore(horaLimiteLlegada) &&
                            //TODO VERIFICAR HORA ULTIMA LLEGADA
                            vueloPermiteAlmacenamientoAeropuerto(vuelos.get(k),sistemaVuelos,cantPaquetes,horaUltimaLlegada)){
                        nextCandidates.add(vuelos.get(k));

                    }
                }
            }
        }
        if (nextCandidates.isEmpty()) {
            // No hay vuelos disponibles en el mismo día, terminar la búsqueda
            return null;
        }
        double[] probabilities = calculateProbabilitiesVuelo(current, nextCandidates);
        return selectNextFlight(probabilities, nextCandidates);
    }

    private static boolean vueloPermiteAlmacenamientoAeropuerto(Vuelo vueloSeleccionado, SistemaVuelos sistemaVuelos,
                                                                int cantPaquetes,LocalDateTime horaUltimaLlegada){
        int destinoVuelo = vueloSeleccionado.getOrigen();
        Aeropuerto aeropuertoOrigen = sistemaVuelos.getAeropuertos().get(destinoVuelo);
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

        return candidates.get(candidates.size() - 1);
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
