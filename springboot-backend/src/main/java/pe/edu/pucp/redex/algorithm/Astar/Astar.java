package pe.edu.pucp.redex.algorithm.Astar;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class Astar {
    ArrayList<Aeropuerto> aeropuertos;
    ArrayList<Vuelo> vuelos;
    HashMap<String, Aeropuerto> mapaAeropuertos;
    Set<Aeropuerto> conjuntoAbierto;
    Set<Aeropuerto> conjuntoCerrado;
    Map<String, String> padres;

    public Astar (){
        //Inicializando variables necesarias para el algoritmo
        LectorArchivos lectorArchivos = new LectorArchivos();
        aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);
        mapaAeropuertos = new HashMap<>();
        for (Aeropuerto aeropuerto : aeropuertos) {
            mapaAeropuertos.put(aeropuerto.getCodigo(), aeropuerto);
        }
        conjuntoAbierto = new HashSet<>();
        conjuntoCerrado = new HashSet<>();
        padres = new HashMap<>();
    }

    //Función para encontrar la ruta
    public List<Aeropuerto> encontrarRuta(Aeropuerto inicio, Aeropuerto destino, String fecha, String hora) {

        Date fechaYHora = parseFechaYHora(fecha, hora);
        // Agregar el nodo inicial al conjunto abierto
        conjuntoAbierto.add(inicio);

        // Inicializar los valores de g y f del nodo inicial
        inicio.setG(0);
        inicio.setF(inicio.getG() + heuristica(inicio, destino));

        // Mientras haya nodos en el conjunto abierto
        while (!conjuntoAbierto.isEmpty()) {
            // Obtener el nodo con el menor valor f en el conjunto abierto
            Aeropuerto nodoActual = obtenerNodoMenorF(conjuntoAbierto);

            // Si el nodo actual es el destino, hemos encontrado la ruta
            if (nodoActual.getCodigo().equals(destino.getCodigo())) {
                return reconstruirRuta(padres,destino, mapaAeropuertos);
            }

            // Mover el nodo actual del conjunto abierto al conjunto cerrado
            conjuntoAbierto.remove(nodoActual);
            conjuntoCerrado.add(nodoActual);

            // Expandir los nodos vecinos del nodo actual
            for (Aeropuerto vecino : nodoActual.getVecinos(vuelos)) {
                // Si el vecino está en el conjunto cerrado, ignorarlo
                if (conjuntoCerrado.contains(vecino)) {
                    continue;
                }

                /*
                // Calcular el costo g del vecino
                double costoPase = costoEntre(nodoActual, vecino);
                //El costo será negativo cuando no se pueda elegir esa ruta por falta de tiempo
                double gVecino = costoPase<0?-1:nodoActual.getG() + costoPase;
                 */

                double gVecino = nodoActual.getG() + costoEntre(nodoActual, vecino);

                if (!conjuntoAbierto.contains(vecino) || gVecino < vecino.getG()) {
                    // Actualizar el nodo padre del vecino
                    padres.put(vecino.getCodigo(), nodoActual.getCodigo());
                    // Actualizar los valores de g y f del vecino
                    vecino.setG(gVecino);
                    vecino.setF(vecino.getG() + heuristica(vecino, destino));

                    // Si el vecino no está en el conjunto abierto, agregarlo
                    if (!conjuntoAbierto.contains(vecino)) {
                         conjuntoAbierto.add(vecino);
                    }
                }
            }
        }

        // Si llegamos aquí, no se encontró una ruta
        return null;
    }

    private double heuristica(Aeropuerto nodo, Aeropuerto destino) {
        // Implementa una heurística adecuada para estimar el costo restante hasta el destino
        // Puede ser la distancia euclidiana, tiempo de vuelo, costo, etc.
        // En este ejemplo, supondremos que la heurística es la distancia recta entre los aeropuertos
        double distanciaX = destino.getLatitud() - nodo.getLatitud();
        double distanciaY = destino.getLongitud() - nodo.getLongitud();
        return Math.sqrt(distanciaX * distanciaX + distanciaY * distanciaY);
    }

    private List<Aeropuerto> reconstruirRuta(Map<String, String> padres, Aeropuerto destino,  HashMap<String, Aeropuerto> mapaAeropuertos) {
        // Reconstruir la ruta desde el nodo final hasta el nodo inicial
        List<Aeropuerto> ruta = new ArrayList<>();
        String nodo = destino.getCodigo();
        while (padres.containsKey(nodo)) {
            ruta.add(0,mapaAeropuertos.get(nodo));
            nodo = padres.get(nodo);
        }
        ruta.add(0,mapaAeropuertos.get(nodo));
        return ruta;
    }

    private Aeropuerto obtenerNodoMenorF(Set<Aeropuerto> conjuntoAbierto) {
        Aeropuerto nodoMenorF = null;
        double menorF = Double.MAX_VALUE;
        for (Aeropuerto nodo : conjuntoAbierto) {
            if (nodo.getF() < menorF) {
                menorF = nodo.getF();
                nodoMenorF = nodo;
            }
        }
        return nodoMenorF;
    }

    private double costoEntre(Aeropuerto origen, Aeropuerto destino) {
        // Implementa una función para calcular el costo entre dos aeropuertos
        // Puede ser la distancia real, tiempo de vuelo, costo del vuelo, etc.
        // En este ejemplo, supondremos que es la distancia euclidiana entre los aeropuertos
        double distanciaX = destino.getLatitud() - origen.getLatitud();
        double distanciaY = destino.getLongitud() - origen.getLongitud();
        return Math.sqrt(distanciaX * distanciaX + distanciaY * distanciaY);
    }

    public static Date parseFechaYHora(String fechaStr, String horaStr) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd HH:mm");
            Date fecha = dateFormat.parse(fechaStr + " " + horaStr);
            return fecha;
        } catch (ParseException e) {
            e.printStackTrace();
            return null;
        }
    }

    private Aeropuerto obtenerAeropuerto(String clave, ArrayList<Aeropuerto> aeropuertos){
        for(Aeropuerto aeropuerto : aeropuertos){
            if(aeropuerto.getCodigo().equals(clave))return aeropuerto;
        }
        return null;
    }

}
