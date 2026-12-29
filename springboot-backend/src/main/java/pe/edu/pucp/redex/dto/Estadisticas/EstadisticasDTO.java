package pe.edu.pucp.redex.dto.Estadisticas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Datos del panel para un periodo. {@code minutosEntrega} es null si no hay envíos planificados. */
public record EstadisticasDTO(int envios, int paquetes, int planificados, int pendientes, int rechazados,
                              int rechazadosSinVuelos, Integer minutosEntrega, List<Dia> dias, List<Ruta> rutas, List<Almacen> almacenes,
                              List<Ocupacion> ocupacionVuelos) {

    public record Dia(LocalDate fecha, int planificados, int pendientes, int rechazados) {
    }

    public record Ruta(String origen, String destino, int envios, int paquetes) {
    }

    /** Hora en la que el almacén estuvo más lleno. */
    public record Almacen(String nombre, int paquetes, int capacidad, LocalDateTime hora) {
    }

    /** Vuelos con paquetes cuya ocupación está entre dos porcentajes, incluido el segundo. */
    public record Ocupacion(int desde, int hasta, int vuelos) {
    }
}
