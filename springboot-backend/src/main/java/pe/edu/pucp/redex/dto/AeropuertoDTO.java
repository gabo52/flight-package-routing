package pe.edu.pucp.redex.dto;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class AeropuertoDTO {
    private int idAeropuerto;
    private String ciudad;
    private int capacidadTotal;

    private int capacidadUsada;



    public int getIdAeropuerto() {
        return idAeropuerto;
    }

    public void setIdAeropuerto(int idAeropuerto) {
        this.idAeropuerto = idAeropuerto;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public int getCapacidadTotal() {
        return capacidadTotal;
    }

    public void setCapacidadTotal(int capacidadTotal) {
        this.capacidadTotal = capacidadTotal;
    }

    public int getCapacidadUsada() {
        return capacidadUsada;
    }

    public void setCapacidadUsada(int capacidadUsada) {
        this.capacidadUsada = capacidadUsada;
    }


}
