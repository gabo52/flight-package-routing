package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SolicitudEnvio {
    private String ciudadOrigen;
    private String fechaOrigen;
    private String horaOrigen;

    private String ciudadDestino;
    private int cantidadPaquetes;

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
