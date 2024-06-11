package pe.edu.pucp.redex.dto.Aeropuerto;

import java.time.LocalDateTime;

public class AeropuertoCapacidadDTO {
    private LocalDateTime fecha;
    private Integer capacidadUsada;

    // Constructor
    public AeropuertoCapacidadDTO(LocalDateTime fecha, Integer capacidadUsada) {
        this.fecha = fecha;
        this.capacidadUsada = capacidadUsada;
    }

    // Getters y Setters
    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Integer getCapacidadUsada() {
        return capacidadUsada;
    }

    public void setCapacidadUsada(Integer capacidadUsada) {
        this.capacidadUsada = capacidadUsada;
    }
}