package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SolicitudEnvio {
    private final String ciudadOrigen;
    private final String fechaOrigen;
    private final String horaOrigen;

    private final String ciudadDestino;
    private final int cantidadPaquetes;

    public String getCiudadOrigen() {
        return ciudadOrigen;
    }

    public String getFechaOrigen() {
        return fechaOrigen;
    }

    public String getHoraOrigen() {
        return horaOrigen;
    }

    public String getCiudadDestino() {
        return ciudadDestino;
    }

    public int getCantidadPaquetes() {
        return cantidadPaquetes;
    }

    public SolicitudEnvio(@JsonProperty("ciudadOrigen") String ciudadOrigen,
                          @JsonProperty("fechaOrigen")String fechaOrigen,
                          @JsonProperty("horaOrigen")String horaOrigen,
                          @JsonProperty("ciudadDestino")String ciudadDestino,
                          @JsonProperty("cantidadPaquetes")int cantidadPaquetes) {
        this.ciudadOrigen = ciudadOrigen;
        this.fechaOrigen = fechaOrigen;
        this.horaOrigen = horaOrigen;
        this.ciudadDestino = ciudadDestino;
        this.cantidadPaquetes = cantidadPaquetes;
    }



}
