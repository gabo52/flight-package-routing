package pe.edu.pucp.redex.model;

import java.time.LocalDateTime;

public class Vuelo {
    private int idVuelo;
    private double distancia;
    private Aeropuerto aeropuertoOrigen;
    private Aeropuerto aeropuertoDestino;
    private LocalDateTime horaSalidaOrigen;
    private LocalDateTime horaLlegadaDestino;
    private int capacidadTotalCarga;
    private int capacidadUsadaCarga;
    private boolean activo;

    public Vuelo(int idVuelo, double distancia, Aeropuerto aeropuertoOrigen, Aeropuerto aeropuertoDestino, LocalDateTime horaSalidaOrigen, LocalDateTime horaLlegadaDestino, int capacidadTotalCarga, int capacidadUsadaCarga, boolean activo) {
        this.idVuelo = idVuelo;
        this.distancia = distancia;
        this.aeropuertoOrigen = aeropuertoOrigen;
        this.aeropuertoDestino = aeropuertoDestino;
        this.horaSalidaOrigen = horaSalidaOrigen;
        this.horaLlegadaDestino = horaLlegadaDestino;
        this.capacidadTotalCarga = capacidadTotalCarga;
        this.capacidadUsadaCarga = capacidadUsadaCarga;
        this.activo = activo;
    }

    public Vuelo(String codigoIATA, String ciudad, String pais, String codigoICAO, int gmt, double latitud, double longitud) {

    }

    public int getIdVuelo() {
        return idVuelo;
    }

    public Aeropuerto getAeropuertoOrigen() {
        return aeropuertoOrigen;
    }

    public Aeropuerto getAeropuertoDestino() {
        return aeropuertoDestino;
    }

    public LocalDateTime getHoraSalidaOrigen() {
        return horaSalidaOrigen;
    }

    public LocalDateTime getHoraLlegadaDestino() {
        return horaLlegadaDestino;
    }

    public int getCapacidadTotalCarga() {
        return capacidadTotalCarga;
    }

    public int getCapacidadUsadaCarga() {
        return capacidadUsadaCarga;
    }

    public boolean isActivo() {
        return activo;
    }

    public double getDistancia() {
        return distancia;
    }

    public void setAeropuertoOrigen(Aeropuerto aeropuertoOrigen) {
        this.aeropuertoOrigen = aeropuertoOrigen;
    }

    public void setAeropuertoDestino(Aeropuerto aeropuertoDestino) {
        this.aeropuertoDestino = aeropuertoDestino;
    }

    public void setHoraSalidaOrigen(LocalDateTime horaSalidaOrigen) {
        this.horaSalidaOrigen = horaSalidaOrigen;
    }

    public void setHoraLlegadaDestino(LocalDateTime horaLlegadaDestino) {
        this.horaLlegadaDestino = horaLlegadaDestino;
    }

    public void imprimirVuelo(){
        System.out.println(this.getHoraLlegadaDestino()+ "  " + this.getHoraSalidaOrigen());
        System.out.println("Vuelo origen: " + this.getAeropuertoOrigen().getCodigo());
        System.out.println("Vuelo destino: " + this.getAeropuertoDestino().getCodigo());
        System.out.println("Distancia: " + this.getDistancia());
    }

    @Override
    public String toString(){
        return aeropuertoOrigen.getCodigo() + " --> " + aeropuertoDestino.getCodigo() + "\n";
    }
}
