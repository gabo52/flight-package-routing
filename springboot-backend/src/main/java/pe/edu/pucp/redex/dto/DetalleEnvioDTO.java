package pe.edu.pucp.redex.dto;

import java.time.LocalDateTime;

public interface DetalleEnvioDTO {
    Long getidVuelo();
    String getciudadOrigen();
    String getzonaHorariaOrigen();
    String getciudadDestino();
    String zonaHorariaDestino();
    LocalDateTime gethoraSalida();
    LocalDateTime gethoraLlegada();
    String getEstado();
}
