package pe.edu.pucp.redex.dto.Estadisticas;

import pe.edu.pucp.redex.model.MotivoRechazo;

import java.time.LocalDateTime;

/** Lo justo de un envío para contarlo, sin cargar sus paquetes ni sus vuelos. */
public record EnvioResumido(String estado, MotivoRechazo motivoRechazo, int paquetes, LocalDateTime salida, LocalDateTime llegada,
                            int origen, int destino) {
}
