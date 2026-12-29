package pe.edu.pucp.redex.algorithm;

import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Encuentra la ruta que llega antes al destino y, si hay empate, la de menos vuelos.
 * Recorre los vuelos una sola vez, por hora de salida (Connection Scan), y anota a qué aeropuertos
 * se puede llegar y cuándo. Un vuelo sirve si se llegó antes a su origen y cumple las reglas.
 */
public class BusquedaExacta implements BuscadorRutas {

    /** Forma de llegar a un aeropuerto. La del origen no tiene vuelo. */
    private record Llegada(LocalDateTime hora, Vuelo vuelo, Llegada anterior, int vuelos) {
        boolean pasaPor(int aeropuerto) {
            for (Llegada llegada = this; llegada.vuelo != null; llegada = llegada.anterior) {
                if (llegada.vuelo.getDestino() == aeropuerto) {
                    return true;
                }
            }
            return false;
        }

        boolean mejorQue(Llegada otra) {
            return otra == null || hora.isBefore(otra.hora) || (hora.equals(otra.hora) && vuelos < otra.vuelos);
        }

        List<Vuelo> ruta() {
            LinkedList<Vuelo> ruta = new LinkedList<>();
            for (Llegada llegada = this; llegada.vuelo != null; llegada = llegada.anterior) {
                ruta.addFirst(llegada.vuelo);
            }
            return new ArrayList<>(ruta);
        }
    }

    @Override
    public List<Vuelo> buscarRuta(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho,
                                  LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        if (origen == destino) {
            return null;
        }
        Map<Integer, List<Llegada>> llegadas = new HashMap<>();
        llegadas.put(origen, List.of(new Llegada(horaDespacho, null, null, 0)));
        Llegada mejor = null;

        for (Vuelo vuelo : sistemaVuelos.getVuelosDesde(horaDespacho)) {
            LocalDateTime tope = mejor == null ? horaLimiteLlegada : mejor.hora();
            if (!vuelo.getHoraSalida().isBefore(tope)) {
                break; // Los siguientes salen aún más tarde: no pueden mejorar la ruta
            }
            if (vuelo.getHoraLlegada().isAfter(tope) || vuelo.getOrigen() == destino || vuelo.getDestino() == origen) {
                continue;
            }
            Llegada conexion = buscarConexion(vuelo, llegadas.get(vuelo.getOrigen()), destino, cantPaquetes,
                    horaLimiteLlegada, sistemaVuelos);
            if (conexion == null) {
                continue;
            }
            Llegada llegada = new Llegada(vuelo.getHoraLlegada(), vuelo, conexion, conexion.vuelos() + 1);
            if (vuelo.getDestino() != destino) {
                llegadas.computeIfAbsent(vuelo.getDestino(), id -> new ArrayList<>()).add(llegada);
            } else if (llegada.mejorQue(mejor)) {
                mejor = llegada;
            }
        }
        return mejor == null ? null : mejor.ruta();
    }

    // Entre las formas de estar a tiempo en el origen del vuelo, la de menos vuelos
    private static Llegada buscarConexion(Vuelo vuelo, List<Llegada> posibles, int destino, int cantPaquetes,
                                          LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos) {
        Llegada mejor = null;
        if (posibles != null) {
            for (Llegada llegada : posibles) {
                if ((mejor == null || llegada.vuelos() < mejor.vuelos())
                        && sistemaVuelos.admite(vuelo, destino, llegada.hora(), cantPaquetes, horaLimiteLlegada)
                        && !llegada.pasaPor(vuelo.getDestino())) {
                    mejor = llegada;
                }
            }
        }
        return mejor;
    }
}
