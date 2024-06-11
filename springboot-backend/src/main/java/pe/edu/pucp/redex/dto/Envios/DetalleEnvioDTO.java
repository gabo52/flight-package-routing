package pe.edu.pucp.redex.dto.Envios;

import java.time.LocalDateTime;

public interface DetalleEnvioDTO {
    Long getidVuelo();
    Long getidAeropuertoOrigen();
    String getciudadOrigen();
    String getzonaHorariaOrigen();
    Long getidAeropuertoDestino();
    String getciudadDestino();
    String getzonaHorariaDestino();
    LocalDateTime gethoraSalida();
    LocalDateTime gethoraLlegada();
    String getEstado();
    Double getporcentajeDisponibilidad();
}
