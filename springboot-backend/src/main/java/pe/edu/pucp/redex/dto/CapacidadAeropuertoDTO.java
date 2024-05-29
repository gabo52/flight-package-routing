package pe.edu.pucp.redex.dto;

import java.time.LocalDateTime;

public interface CapacidadAeropuertoDTO {

    int getIdAeropuerto();
    LocalDateTime getHora();
    int getCapacidadUsada();
    int getcapacidadTotal();
    String getnombreAeropuerto();
}
