package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class Envio {
    private int idEnvio;
    private String numeroTracking;
    private String codigo;
    private int numeroPaquetes;
    private Aeropuerto aeropuertoOrigen;
    private LocalDateTime horaRealSalidaOrigen;
    private Aeropuerto aeropuertoDestino;

    private LocalDateTime horaRealLlegadaDestino;
    private LocalDateTime horaEstimadaLlegada;
    private double distanciaTotal;
    private double distanciaRecorrida;
    private String estado;
    private boolean activo;



    public Envio(int idEnvio, String numeroTracking, String codigo, int numeroPaquetes, Aeropuerto aeropuertoOrigen, LocalDateTime horaRealSalidaOrigen, Aeropuerto aeropuertoDestino, LocalDateTime horaRealLlegadaDestino, LocalDateTime horaEstimadaLlegada, double distanciaTotal, double distanciaRecorrida, String estado, boolean activo) {
        this.idEnvio = idEnvio;
        this.numeroTracking = numeroTracking;
        this.codigo = codigo;
        this.numeroPaquetes = numeroPaquetes;
        this.aeropuertoOrigen = aeropuertoOrigen;
        this.horaRealSalidaOrigen = horaRealSalidaOrigen;
        this.aeropuertoDestino = aeropuertoDestino;
        this.horaRealLlegadaDestino = horaRealLlegadaDestino;
        this.horaEstimadaLlegada = horaEstimadaLlegada;
        this.distanciaTotal = distanciaTotal;
        this.distanciaRecorrida = distanciaRecorrida;
        this.estado = estado;
        this.activo = activo;
    }



    public int getIdEnvio() {
        return idEnvio;
    }

    public String getNumeroTracking() {
        return numeroTracking;
    }

    public String getCodigo() {
        return codigo;
    }

    public int getNumeroPaquetes() {
        return numeroPaquetes;
    }

    public Aeropuerto getAeropuertoOrigen() {
        return aeropuertoOrigen;
    }

    public Aeropuerto getAeropuertoDestino() {
        return aeropuertoDestino;
    }

    public LocalDateTime getHoraEstimadaLlegada() {
        return horaEstimadaLlegada;
    }

    public double getDistanciaTotal() {
        return distanciaTotal;
    }

    public double getDistanciaRecorrida() {
        return distanciaRecorrida;
    }

    public String getEstado() {
        return estado;
    }

    public boolean isActivo() {
        return activo;
    }

    public LocalDateTime getHoraRealLlegadaDestino() {
        return horaRealLlegadaDestino;
    }

    public LocalDateTime getHoraRealSalidaOrigen() {
        return horaRealSalidaOrigen;
    }
}
