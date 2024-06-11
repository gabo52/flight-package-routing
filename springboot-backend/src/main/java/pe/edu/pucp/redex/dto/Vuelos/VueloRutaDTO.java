package pe.edu.pucp.redex.dto.Vuelos;

import java.time.LocalDateTime;

public class VueloRutaDTO {
    private int idVuelo;
    private String nombreOrigen;

    private String paisOrigen;
    private String codigoOrigen;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private String nombreDestino;
    private String paisDestino;
    private String codigoDestino;
    private Double latitudDestino;
    private Double longitudDestino;
    private LocalDateTime horaRealSalidaOrigen;
    private LocalDateTime horaRealLlegadaDestino;
    private int idAeropuertoOrigen;
    private int idAeropuertoDestino;
    private int capacidadTotal;
    private int capacidadTotalDisponible;

    public VueloRutaDTO(int idVuelo, String nombreOrigen, String paisOrigen, String codigoOrigen,
                        Double latitudOrigen, Double longitudOrigen, String nombreDestino, String paisDestino,
                        String codigoDestino, Double latitudDestino, Double longitudDestino,
                        LocalDateTime horaRealSalidaOrigen, LocalDateTime horaRealLlegadaDestino,
                        int idAeropuertoOrigen, int idAeropuertoDestino, int capacidadTotal,
                        int capacidadTotalDisponible) {
        this.idVuelo = idVuelo;
        this.nombreOrigen = nombreOrigen;
        this.paisOrigen = paisOrigen;
        this.codigoOrigen = codigoOrigen;
        this.latitudOrigen = latitudOrigen;
        this.longitudOrigen = longitudOrigen;
        this.nombreDestino = nombreDestino;
        this.paisDestino = paisDestino;
        this.codigoDestino = codigoDestino;
        this.latitudDestino = latitudDestino;
        this.longitudDestino = longitudDestino;
        this.horaRealSalidaOrigen = horaRealSalidaOrigen;
        this.horaRealLlegadaDestino = horaRealLlegadaDestino;
        this.idAeropuertoOrigen = idAeropuertoOrigen;
        this.idAeropuertoDestino = idAeropuertoDestino;
        this.capacidadTotal = capacidadTotal;
        this.capacidadTotalDisponible = capacidadTotalDisponible;
    }

    public int getIdVuelo() {
        return idVuelo;
    }

    public void setIdVuelo(int idVuelo) {
        this.idVuelo = idVuelo;
    }

    public String getNombreOrigen() {
        return nombreOrigen;
    }

    public void setNombreOrigen(String nombreOrigen) {
        this.nombreOrigen = nombreOrigen;
    }

    public String getCodigoOrigen() {
        return codigoOrigen;
    }

    public void setCodigoOrigen(String codigoOrigen) {
        this.codigoOrigen = codigoOrigen;
    }

    public Double getLatitudOrigen() {
        return latitudOrigen;
    }

    public void setLatitudOrigen(Double latitudOrigen) {
        this.latitudOrigen = latitudOrigen;
    }

    public Double getLongitudOrigen() {
        return longitudOrigen;
    }

    public void setLongitudOrigen(Double longitudOrigen) {
        this.longitudOrigen = longitudOrigen;
    }

    public String getNombreDestino() {
        return nombreDestino;
    }

    public void setNombreDestino(String nombreDestino) {
        this.nombreDestino = nombreDestino;
    }

    public String getCodigoDestino() {
        return codigoDestino;
    }

    public void setCodigoDestino(String codigoDestino) {
        this.codigoDestino = codigoDestino;
    }

    public Double getLatitudDestino() {
        return latitudDestino;
    }

    public void setLatitudDestino(Double latitudDestino) {
        this.latitudDestino = latitudDestino;
    }

    public Double getLongitudDestino() {
        return longitudDestino;
    }

    public void setLongitudDestino(Double longitudDestino) {
        this.longitudDestino = longitudDestino;
    }

    public LocalDateTime getHoraRealSalidaOrigen() {
        return horaRealSalidaOrigen;
    }

    public void setHoraRealSalidaOrigen(LocalDateTime horaRealSalidaOrigen) {
        this.horaRealSalidaOrigen = horaRealSalidaOrigen;
    }

    public LocalDateTime getHoraRealLlegadaDestino() {
        return horaRealLlegadaDestino;
    }

    public void setHoraRealLlegadaDestino(LocalDateTime horaRealLlegadaDestino) {
        this.horaRealLlegadaDestino = horaRealLlegadaDestino;
    }


    public int getIdAeropuertoOrigen() {
        return idAeropuertoOrigen;
    }

    public void setIdAeropuertoOrigen(int idAeropuertoOrigen) {
        this.idAeropuertoOrigen = idAeropuertoOrigen;
    }

    public int getIdAeropuertoDestino() {
        return idAeropuertoDestino;
    }

    public void setIdAeropuertoDestino(int idAeropuertoDestino) {
        this.idAeropuertoDestino = idAeropuertoDestino;
    }

    public int getCapacidadTotal() {
        return capacidadTotal;
    }

    public void setCapacidadTotal(int capacidadTotal) {
        this.capacidadTotal = capacidadTotal;
    }

    public int getCapacidadTotalDisponible() {
        return capacidadTotalDisponible;
    }

    public void setCapacidadTotalDisponible(int capacidadTotalDisponible) {
        this.capacidadTotalDisponible = capacidadTotalDisponible;
    }

    public String getPaisOrigen() {
        return paisOrigen;
    }

    public void setPaisOrigen(String paisOrigen) {
        this.paisOrigen = paisOrigen;
    }

    public String getPaisDestino() {
        return paisDestino;
    }

    public void setPaisDestino(String paisDestino) {
        this.paisDestino = paisDestino;
    }
}
