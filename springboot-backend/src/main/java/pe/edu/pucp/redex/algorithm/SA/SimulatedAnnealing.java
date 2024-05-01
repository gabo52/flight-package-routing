package pe.edu.pucp.redex.algorithm.SA;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class SimulatedAnnealing {
    double temperaturaInicial;
    double temperaturaFinal;
    double factorEnfriamiento;
    int iteracionesPorTemperatura;
    ArrayList<Aeropuerto> aeropuertos;
    ArrayList<Vuelo> vuelos;
    private Map<Aeropuerto, List<Vuelo>> vuelosPorAeropuerto;

    public SimulatedAnnealing(double temperaturaInicial, double temperaturaFinal, double factorEnfriamiento, int iteracionesPorTemperatura) {
        this.temperaturaInicial = temperaturaInicial;
        this.temperaturaFinal = temperaturaFinal;
        this.factorEnfriamiento = factorEnfriamiento;
        this.iteracionesPorTemperatura = iteracionesPorTemperatura;
        LectorArchivos lectorArchivos = new LectorArchivos();
        this.aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        this.vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);
        this.vuelosPorAeropuerto = new HashMap<>();
        // Llenar el mapa con los vuelos por aeropuerto
        for (Aeropuerto aeropuerto : aeropuertos) {
            List<Vuelo> vuelosDesdeAeropuerto = obtenerVuelosDesdeAeropuerto(aeropuerto, vuelos);
            vuelosPorAeropuerto.put(aeropuerto, vuelosDesdeAeropuerto);
        }
    }

    public Ruta encontrarRuta(Aeropuerto origen, Aeropuerto destino, int horaMaxima) {
        Ruta mejorRuta = new Ruta(); // Ruta inicial
        // Generar solución inicial aleatoria
        Ruta solucionActual = generarSolucionInicial(origen, destino);
        int temperatura = (int) temperaturaInicial;

        while (temperatura > temperaturaFinal) {
            for (int i = 0; i < iteracionesPorTemperatura; i++) {
                Ruta vecina = generarVecina(solucionActual);
                // Calcular energía de las soluciones
                int energiaActual = calcularEnergia(solucionActual, horaMaxima);
                int energiaVecina = calcularEnergia(vecina, horaMaxima);

                if (aceptarSolucion(energiaActual, energiaVecina, temperatura)) {
                    solucionActual = vecina;
                    if (energiaVecina < calcularEnergia(mejorRuta, horaMaxima)) {
                        mejorRuta = vecina;
                    }
                }
            }
            temperatura *= factorEnfriamiento;
        }

        return mejorRuta;
    }

    private Ruta generarSolucionInicial(Aeropuerto origen, Aeropuerto destino) {
        // Generar una ruta aleatoria desde el origen hasta el destino
        Ruta rutaInicial = new Ruta();
        Random rand = new Random();

        // Obtener lista de aeropuertos intermedios
        Aeropuerto aeropuertoIntermedio = obtenerAeropuertosIntermedios(origen, destino);

        // Agregar un vuelo aleatorio desde el origen hasta un aeropuerto intermedio
        Vuelo vueloOrigen = obtenerVueloAleatorio(origen, aeropuertoIntermedio);
        rutaInicial.vuelos.add(vueloOrigen);

        // Agregar un vuelo desde el aeropuerto intermedio hasta el destino
        Vuelo vueloDestino = obtenerVueloAleatorio(aeropuertoIntermedio, destino);
        rutaInicial.vuelos.add(vueloDestino);

        return rutaInicial;
    }

    private Aeropuerto obtenerAeropuertosIntermedios(Aeropuerto origen, Aeropuerto destino) {
        Random rand = new Random();
        Aeropuerto aeropuertoIntermedio = null;

        // Obtener la lista de vuelos desde el aeropuerto de origen
        List<Vuelo> vuelosDesdeOrigen = vuelosPorAeropuerto.get(origen);

        // Si hay vuelos desde el origen, buscar un aeropuerto intermedio
        if (vuelosDesdeOrigen != null && !vuelosDesdeOrigen.isEmpty()) {
            // Filtrar los vuelos que lleguen al destino
            List<Vuelo> vuelosAlDestino = vuelosDesdeOrigen.stream()
                    .filter(vuelo -> vuelo.getAeropuertoDestino().equals(destino))
                    .collect(Collectors.toList());

            // Si hay vuelos desde el origen al destino, seleccionar uno aleatorio como aeropuerto intermedio
            if (!vuelosAlDestino.isEmpty()) {
                Vuelo vueloIntermedio = vuelosAlDestino.get(rand.nextInt(vuelosAlDestino.size()));
                aeropuertoIntermedio = vueloIntermedio.getAeropuertoOrigen();
            }
        }

        return aeropuertoIntermedio;
    }

    private Vuelo obtenerVueloAleatorio(Aeropuerto origen, Aeropuerto destino) {
        Random rand = new Random();
        Vuelo vueloAleatorio = null;

        // Obtener la lista de vuelos desde el aeropuerto de origen
        List<Vuelo> vuelosDesdeOrigen = vuelosPorAeropuerto.get(origen);

        // Si hay vuelos desde el origen, seleccionar uno aleatorio que llegue al destino
        if (vuelosDesdeOrigen != null && !vuelosDesdeOrigen.isEmpty()) {
            List<Vuelo> vuelosAlDestino = vuelosDesdeOrigen.stream()
                    .filter(vuelo -> vuelo.getAeropuertoDestino().equals(destino))
                    .collect(Collectors.toList());

            if (!vuelosAlDestino.isEmpty()) {
                vueloAleatorio = vuelosAlDestino.get(rand.nextInt(vuelosAlDestino.size()));
            }
        }

        return vueloAleatorio;
    }

    private Ruta generarVecina(Ruta ruta) {
        // Generar una solución vecina a partir de la ruta actual
        Ruta rutaVecina = new Ruta();
        Random rand = new Random();

        // Copiar los vuelos de la ruta actual
        for (Vuelo vuelo : ruta.vuelos) {
            rutaVecina.vuelos.add(vuelo);
        }

        // Modificar aleatoriamente la ruta vecina (por ejemplo, cambiar un vuelo)
        int indiceVueloModificado = rand.nextInt(rutaVecina.vuelos.size());
        Vuelo vueloModificado = rutaVecina.vuelos.get(indiceVueloModificado);
        Aeropuerto nuevoDestino = obtenerAeropuertoAleatorioExcepto(vueloModificado.getAeropuertoOrigen(), vueloModificado.getAeropuertoDestino());
        Vuelo nuevoVuelo = obtenerVueloAleatorio(vueloModificado.getAeropuertoOrigen(), nuevoDestino);
        rutaVecina.vuelos.set(indiceVueloModificado, nuevoVuelo);

        return rutaVecina;
    }

    private Aeropuerto obtenerAeropuertoAleatorioExcepto(Aeropuerto origen, Aeropuerto destino) {
        Random rand = new Random();
        Aeropuerto aeropuertoAleatorio = null;

        // Obtener una lista de aeropuertos que no sean ni el origen ni el destino
        List<Aeropuerto> aeropuertosExceptoOrigenYDestino = new ArrayList<>(aeropuertos);
        aeropuertosExceptoOrigenYDestino.remove(origen);
        aeropuertosExceptoOrigenYDestino.remove(destino);

        // Si hay aeropuertos disponibles, seleccionar uno aleatorio de la lista
        if (!aeropuertosExceptoOrigenYDestino.isEmpty()) {
            aeropuertoAleatorio = aeropuertosExceptoOrigenYDestino.get(rand.nextInt(aeropuertosExceptoOrigenYDestino.size()));
        }

        return aeropuertoAleatorio;
    }

    private int calcularEnergia(Ruta ruta, int horaMaxima) {
        // Calcular la "energía" de una solución (puede ser tiempo total de vuelo, número de escalas, etc.)
        int tiempoTotal = 0;
        LocalDateTime horaLlegada = null;

        for (Vuelo vuelo : ruta.vuelos) {
            // Calcula la diferencia de horas entre la salida y la llegada de cada vuelo
            long horasVuelo = vuelo.getHoraSalidaOrigen().until(vuelo.getHoraLlegadaDestino(), ChronoUnit.HOURS);
            tiempoTotal += horasVuelo;
            horaLlegada = vuelo.getHoraLlegadaDestino();
        }

        // Verifica si la hora de llegada excede el límite máximo
        if (horaLlegada != null && horaLlegada.getHour() > horaMaxima) {
            return Integer.MAX_VALUE; // Asignamos un valor alto para indicar que esta ruta no es válida
        }

        // Podrías definir la energía como el tiempo total de vuelo, número de escalas, etc.
        return tiempoTotal;
    }

    private List<Vuelo> obtenerVuelosDesdeAeropuerto(Aeropuerto aeropuerto, ArrayList<Vuelo> vuelos) {
        // Filtrar los vuelos que parten del aeropuerto dado
        return vuelos.stream()
                .filter(vuelo -> vuelo.getAeropuertoOrigen().equals(aeropuerto))
                .collect(Collectors.toList());
    }

    private boolean aceptarSolucion(int energiaActual, int energiaVecina, double temperatura) {
        // Función de aceptación probabilística
        // Implementa la función de aceptación probabilística (criterio de Metropolis)
        // Se acepta la solución si la energía de la solución vecina es menor o según la probabilidad
        if (energiaVecina < energiaActual) {
            return true; // Acepta la solución vecina si su energía es menor
        } else {
            // Calcula la probabilidad de aceptación según la temperatura
            double probabilidad = Math.exp((energiaActual - energiaVecina) / temperatura);
            // Genera un número aleatorio entre 0 y 1
            double aleatorio = Math.random();
            // Acepta la solución vecina si el número aleatorio es menor que la probabilidad
            return aleatorio < probabilidad;
        }
    }
}
