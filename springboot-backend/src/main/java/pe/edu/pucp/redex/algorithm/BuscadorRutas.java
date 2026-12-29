package pe.edu.pucp.redex.algorithm;

import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.util.List;

public interface BuscadorRutas {
    /** Devuelve los vuelos que llevan todos los paquetes juntos al destino, o null si no hay ruta. No reserva nada. */
    List<Vuelo> buscarRuta(int origen, int destino, int cantPaquetes, LocalDateTime horaDespacho,
                           LocalDateTime horaLimiteLlegada, SistemaVuelos sistemaVuelos);
}
