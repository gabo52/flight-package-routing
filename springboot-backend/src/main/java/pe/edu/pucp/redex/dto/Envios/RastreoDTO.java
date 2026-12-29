package pe.edu.pucp.redex.dto.Envios;

import pe.edu.pucp.redex.model.MotivoRechazo;

import java.time.LocalDateTime;
import java.util.List;

/** Lo que ve quien busca un envío por su número de rastreo. Las horas están en GMT. */
public record RastreoDTO(String numeroTracking, String estado, MotivoRechazo motivoRechazo, int numeroPaquetes, Lugar origen, Lugar destino,
                         LocalDateTime salida, LocalDateTime llegada, List<Ruta> rutas) {

    public record Lugar(String codigo, String nombre) {
    }

    /** Paquetes del envío que viajan juntos. Un envío que no cabe en una sola ruta tiene varias. */
    public record Ruta(int paquetes, String ubicacion, List<Tramo> vuelos) {
    }

    public record Tramo(Lugar origen, Lugar destino, LocalDateTime salida, LocalDateTime llegada) {
    }
}
