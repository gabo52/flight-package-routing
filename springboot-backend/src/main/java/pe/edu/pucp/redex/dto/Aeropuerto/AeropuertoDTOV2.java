package pe.edu.pucp.redex.dto.Aeropuerto;

public class AeropuertoDTOV2 {
    private int idAeropuerto;
    private String ciudad;
    private int capacidadTotal;

    private int capacidadUsada;
    private double latitud;
    private double longitud;
    private String pais;

    public double getLatitud() {
        return latitud;
    }

    public void setLatitud(double latitud) {
        this.latitud = latitud;
    }

    public double getLongitud() {
        return longitud;
    }

    public void setLongitud(double longitud) {
        this.longitud = longitud;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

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
