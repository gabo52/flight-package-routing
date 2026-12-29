package pe.edu.pucp.redex.dto.Envios;

import java.time.LocalDateTime;
import java.util.List;

/** Una página de la lista de envíos, sin sus paquetes ni sus vuelos. {@code total} cuenta los de todas las páginas. */
public record PaginaEnviosDTO(long total, List<Fila> envios) {

    public record Fila(int idEnvio, String continenteOrigen, String ciudadOrigen, String continenteDestino,
                       String ciudadDestino, LocalDateTime horaCreacion, String estado) {
    }
}
