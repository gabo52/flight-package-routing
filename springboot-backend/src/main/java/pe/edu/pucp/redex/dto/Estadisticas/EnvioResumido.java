package pe.edu.pucp.redex.dto.Estadisticas;

import java.time.LocalDateTime;

/** Lo justo de un envío para contarlo, sin cargar sus paquetes ni sus vuelos. */
public record EnvioResumido(String estado, int paquetes, LocalDateTime salida, LocalDateTime llegada,
                            int origen, int destino) {
}
