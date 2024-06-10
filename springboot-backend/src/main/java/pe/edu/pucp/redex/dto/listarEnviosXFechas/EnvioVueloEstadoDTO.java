package pe.edu.pucp.redex.dto.listarEnviosXFechas;

import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EnvioVueloEstadoDTO {
    private int idEnvio;
    private String numeroTracking;
    private String codigo;
    private int numeroPaquetes;
    private Aeropuerto aeropuertoOrigen;
    private Aeropuerto aeropuertoDestino;
    private List<Paquete> paquetes;
    private LocalDateTime horaRealSalidaOrigen;
    private LocalDateTime horaRealLlegadaDestino;
    private LocalDateTime horaMaximaLlegada;
    private String estado;
    private boolean interContinental;
    private LocalDateTime horaCreacion;
    private List<VueloEstadoDTO> vuelos;

    public int getIdEnvio() {
        return idEnvio;
    }

    public void setIdEnvio(int idEnvio) {
        this.idEnvio = idEnvio;
    }

    public String getNumeroTracking() {
        return numeroTracking;
    }

    public void setNumeroTracking(String numeroTracking) {
        this.numeroTracking = numeroTracking;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getNumeroPaquetes() {
        return numeroPaquetes;
    }

    public void setNumeroPaquetes(int numeroPaquetes) {
        this.numeroPaquetes = numeroPaquetes;
    }

    public Aeropuerto getAeropuertoOrigen() {
        return aeropuertoOrigen;
    }

    public void setAeropuertoOrigen(Aeropuerto aeropuertoOrigen) {
        this.aeropuertoOrigen = aeropuertoOrigen;
    }

    public Aeropuerto getAeropuertoDestino() {
        return aeropuertoDestino;
    }

    public void setAeropuertoDestino(Aeropuerto aeropuertoDestino) {
        this.aeropuertoDestino = aeropuertoDestino;
    }

    public List<Paquete> getPaquetes() {
        return paquetes;
    }

    public void setPaquetes(List<Paquete> paquetes) {
        this.paquetes = paquetes;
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

    public LocalDateTime getHoraMaximaLlegada() {
        return horaMaximaLlegada;
    }

    public void setHoraMaximaLlegada(LocalDateTime horaMaximaLlegada) {
        this.horaMaximaLlegada = horaMaximaLlegada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isInterContinental() {
        return interContinental;
    }

    public void setInterContinental(boolean interContinental) {
        this.interContinental = interContinental;
    }

    public LocalDateTime getHoraCreacion() {
        return horaCreacion;
    }

    public void setHoraCreacion(LocalDateTime horaCreacion) {
        this.horaCreacion = horaCreacion;
    }

    public List<VueloEstadoDTO> getVuelos() {
        return vuelos;
    }

    public void setVuelos(List<VueloEstadoDTO> vuelos) {
        this.vuelos = vuelos;
    }

}
