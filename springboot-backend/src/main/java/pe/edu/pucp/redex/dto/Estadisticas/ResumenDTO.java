package pe.edu.pucp.redex.dto.Estadisticas;

import java.time.LocalDateTime;
import java.util.List;

/** Datos de la página de inicio. Las horas están en GMT; las de los vuelos son null si no hay ninguno. */
public record ResumenDTO(long enCurso, long pendientes, long rechazados, long vuelos, LocalDateTime primerVuelo,
                         LocalDateTime ultimoVuelo, List<EnvioReciente> ultimosEnvios) {

    public record EnvioReciente(String numeroTracking, String origen, String destino, LocalDateTime fecha,
                                int paquetes, String estado) {
    }
}
