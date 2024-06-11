package pe.edu.pucp.redex.dto.Envios;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDateTime;

@JsonPropertyOrder({"idVuelo", "nombreOrigen", "paisOrigen", "codigoOrigen", "latitudOrigen", "longitudOrigen", "nombreDestino", "paisDestino", "codigoDestino", "latitudDestino", "longitudDestino", "inicio", "fin", "idAeropuertoOrigen", "idAeropuertoDestino", "capacidadTotal", "capacidadTotalDisponible"})
public interface TrayectoriasEnviosDTO {
    Long getIdVuelo();
    String getNombreOrigen();
    String getPaisOrigen();
    String getCodigoOrigen();
    Double getLatitudOrigen();
    Double getLongitudOrigen();
    String getNombreDestino();
    String getPaisDestino();
    String getCodigoDestino();
    Double getLatitudDestino();
    Double getLongitudDestino();
    LocalDateTime getInicio();
    LocalDateTime getFin();
    Long getIdAeropuertoOrigen();
    Long getIdAeropuertoDestino();
    Integer getCapacidadTotal();
    Integer getCapacidadTotalDisponible();
}
