package pe.edu.pucp.redex.dto;

import java.time.LocalDateTime;

public interface VueloDTO {
    Long getidVuelo();
    String getciudadOrigen();
    Double getlongitudOrigen();
    Double getlatitudOrigen();
    String getciudadDestino();
    Double getlongitudDestino();
    Double getlatitudDestino();
    LocalDateTime getInicio();
    LocalDateTime getFin();
}
