package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

public class Envio {
    private final int idEnvio;
    private final String numeroTracking;
    private final String codigo;
    private final int numeroPaquetes;
    private final Aeropuerto aeropuertoOrigen;
    private final LocalDateTime horaRealSalidaOrigen;
    private final Aeropuerto aeropuertoDestino;

    private final LocalDateTime horaRealLlegadaDestino;
    private final LocalDateTime horaEstimadaLlegada;
    private final double distanciaTotal;
    private final double distanciaRecorrida;
    private final String estado;
    private final boolean activo;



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
