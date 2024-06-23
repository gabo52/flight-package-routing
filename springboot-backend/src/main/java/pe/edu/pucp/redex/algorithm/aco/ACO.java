package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class ACO {
    private static int NROENVIOSPROCESADOS = 476;
    private static final int MAX_ITERATIONS = 20;
    private static final int NUM_ANTS = 20;
    private static final double ALPHA = 1; // Importancia de la feromona
    private static final double BETA = 1; // Importancia de la visibilidad
    private static final double RHO = 0.5; // Tasa de evaporación de feromonas
    private static final double Q = 500; // Cantidad de feromonas depositadas por cada hormiga
    private static final double INITIAL_PHEROMONE = 0.1; // Nivel inicial de feromona
    private static final double[][] visibility = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];
    private static double[][] pheromones = new double[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];
    private static boolean[][] rutaUsada = new boolean[SistemaVuelos.NUM_AEROPUERTOS][SistemaVuelos.NUM_AEROPUERTOS];

    //IDEA hay que ver la cantidad de vuelos intercontinentales y los del mismo continente
    public static void procesarEnvios(SistemaVuelos sistemaVuelos, List<Envio> envios){

        if(envios == null){
            System.out.println("Envios no cargados");
            return;
        }
        System.out.println("============================================================");
        List<Envio> enviosNoProcesados = new ArrayList<>();
        List<Integer> indexEnviosNoProcesados = new ArrayList<>();
        for(int i=0; i<NROENVIOSPROCESADOS && i<envios.size();i++){
            Envio envioActual = envios.get(i);
            int origen = envioActual.getAeropuertoOrigen().getIdAeropuerto();
            int destino = envioActual.getAeropuertoDestino().getIdAeropuerto();
            int numPaquetes = envioActual.getNumeroPaquetes();
            LocalDateTime horaLimiteLlegada = envioActual.getHoraMaximaLlegada();
            LocalDateTime horaDespacho = envioActual.getHoraRealSalidaOrigen();
            List<Vuelo> vuelos = ACO.findRoute(origen,destino,numPaquetes,horaDespacho,horaLimiteLlegada,sistemaVuelos);
            System.out.println("Solicitud de envio nro: "+ (i+1));
            if(vuelos == null){
                enviosNoProcesados.add(envioActual);
                indexEnviosNoProcesados.add(i);
            }
            Utils.imprimirSolucionSolicitudEnvio(sistemaVuelos,vuelos, origen, destino, numPaquetes, horaDespacho);
        }
        System.out.println("La cantidad de rutas no encontradas fue: "+ enviosNoProcesados.size());
        for(int indexNoEnviado: indexEnviosNoProcesados){
            System.out.println(indexNoEnviado );
        }
    }


    public static Envio procesarEnvio(Envio envioActual, SistemaVuelos sistemaVuelos){

        int origen = envioActual.getAeropuertoOrigen().getIdAeropuerto();
        int destino = envioActual.getAeropuertoDestino().getIdAeropuerto();
        int numPaquetes = envioActual.getNumeroPaquetes();
        LocalDateTime horaLimiteLlegada = envioActual.getHoraMaximaLlegada();
        LocalDateTime horaDespacho = envioActual.getHoraRealSalidaOrigen();
        List<Vuelo> vuelos = ACO.findRoute(origen,destino,numPaquetes,horaDespacho,horaLimiteLlegada,sistemaVuelos);
        List<Paquete> paquetes = envioActual.getPaquetes();

        if(vuelos != null){
            envioActual.setVuelos(vuelos);
            envioActual.setEstado("Planificado");
            LocalDateTime ultimaHoraLlegada = envioActual.actualizarHoraRealLlegadaUltimoVuelo();
            for (Paquete paquete : paquetes) {
                paquete.setEstado("Planificado");
                paquete.setVuelos(vuelos);
                paquete.setHoraRealLlegadaDestino(ultimaHoraLlegada);
            }
        }else{
            boolean rechazado = false;
            for(int i=0;i<numPaquetes;i++){
                Paquete paquete = envioActual.getPaquetes().get(i);
                if(!rechazado){
                    List<Vuelo> vuelosPaquete = ACO.findRoute(origen,destino,1,horaDespacho,horaLimiteLlegada,sistemaVuelos);
                    if(vuelosPaquete==null){
                        rechazado=true;
                        paquete.setEstado("Rechazado");
                        System.out.println("Paquete rechazado");
                    }else{
                        paquete.setVuelos(vuelosPaquete);
                        //Hacer mas descripctivo
                        paquete.setEstado("Planificado");
                    }
                }else{
                    paquete.setEstado("Rechazado");
                }
            }

            if(rechazado){
                envioActual.setEstado("Rechazado");
            }else{
                envioActual.setEstado("Planificado");
            }

        }
        return envioActual;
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
                    rutaUsada[origen-1][siguienteVuelo.getDestino()-1] = true;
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
        //Los indices de get vuelos estan desplazados un valor
        for (int j = 1; j <= SistemaVuelos.NUM_AEROPUERTOS; j++) {
            if (j != current && !sistemaVuelos.getVuelos(current-1, j-1).isEmpty() && !rutaActual.contains(j)) {
                List<Vuelo> vuelos = sistemaVuelos.getVuelos(current-1,j-1);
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
                    }
                }
            }
        }
        if (nextCandidates.isEmpty()) {
            // No hay vuelos disponibles en el mismo día, terminar la búsqueda
            return null;
        }

        //TODO revisar que la metrica de probabilitie sea correcta debe ser desde hora llegada actual hasta
        //TODO hora llegadad del siguiente vuelo
        double[] probabilities = calculateProbabilitiesVuelo(current, nextCandidates);
        //TODO revisar que se use el roulette wheel
        return selectNextFlight(probabilities, nextCandidates);
    }


    private static boolean vueloPermiteAlmacenamientoAeropuerto(Vuelo vueloSeleccionado, SistemaVuelos sistemaVuelos,
                                                                int cantPaquetes,LocalDateTime horaUltimaLlegada){
        int origenVuelo = vueloSeleccionado.getOrigen()-1;
        Aeropuerto aeropuertoOrigen = sistemaVuelos.getAeropuertos().get(origenVuelo);
        LocalDateTime horaSalidaVuelo = vueloSeleccionado.getHoraSalida();
        return aeropuertoOrigen.verificarDisponibilidadAlmacenamiento(horaUltimaLlegada,horaSalidaVuelo,cantPaquetes);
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

    private static double[] calculateProbabilitiesVuelo(int current, List<Vuelo> candidates) {
        double[] probabilities = new double[candidates.size()];
        double total = 0;

        for (int i = 0; i < candidates.size(); i++) {
            probabilities[i] = Math.pow(pheromones[current-1][candidates.get(i).getDestino()-1], ALPHA)
                    * Math.pow(visibility[current-1][candidates.get(i).getDestino()-1], BETA);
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
            double routeLength = calculateFlightRouteLength(flightRoute, sistemaVuelos);
            double pheromoneDelta = Q / routeLength;
            for (int i = 0; i < flightRoute.size() - 1; i++) {
                Vuelo currentFlight = flightRoute.get(i);
                int origin = currentFlight.getOrigen()-1;
                int destination = currentFlight.getDestino()-1;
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

}
