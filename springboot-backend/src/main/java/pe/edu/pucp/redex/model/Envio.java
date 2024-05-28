package pe.edu.pucp.redex.model;

import jakarta.persistence.*;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="Envio")
public class Envio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_envio")
    private int idEnvio;
    @Column(name="numero_tracking")
    private String numeroTracking;
    @Column(name="codigo")
    private String codigo;
    @Column(name="numero_paquetes")
    private int numeroPaquetes;
    @ManyToOne()
    @JoinColumn(name = "id_aeropuerto_origen")
    private Aeropuerto aeropuertoOrigen;
    @ManyToOne()
    @JoinColumn(name = "id_aeropuerto_destino")
    private Aeropuerto aeropuertoDestino;

    @Column(name="hora_GMT_salida_origen")
    private LocalDateTime horaRealSalidaOrigen;
    @Column(name="hora_GMT_llegada_destino")
    private LocalDateTime horaRealLlegadaDestino;
    @Column(name="hora_GMT_estimada_llegada")
    private LocalDateTime horaEstimadaLlegada;
    @Column(name="distancia_total")
    private double distanciaTotal;
    @Column(name="distancia_recorrida")
    private double distanciaRecorrida;
    @Column(name = "estado")
    private String estado;
    @Column(name="intercontinental")
    private boolean interContinental;
    @Column(name="horaCreacion")
    private LocalDateTime horaCreacion;
    @Column(name="activo")
    private boolean activo = true;


    @ManyToMany
    @JoinTable(
            name = "envio_x_vuelo",
            joinColumns = @JoinColumn(name = "id_envio"),
            inverseJoinColumns = @JoinColumn(name = "id_vuelo")
    )
    private List<Vuelo> vuelos;


    public Envio() {

    }

    public Envio(int idEnvio, String numeroTracking, String codigo, int numeroPaquetes, Aeropuerto aeropuertoOrigen,
                 LocalDateTime horaRealSalidaOrigen, Aeropuerto aeropuertoDestino, LocalDateTime horaRealLlegadaDestino,
                 LocalDateTime horaEstimadaLlegada, double distanciaTotal, double distanciaRecorrida, String estado,
                 boolean activo, boolean interContinental, LocalDateTime horaCreacion) {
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
        this.interContinental = interContinental;
        this.horaCreacion = horaCreacion;
    }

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

    public LocalDateTime getHoraRealSalidaOrigen() {
        return horaRealSalidaOrigen;
    }

    public void setHoraRealSalidaOrigen(LocalDateTime horaRealSalidaOrigen) {
        this.horaRealSalidaOrigen = horaRealSalidaOrigen;
    }

    public Aeropuerto getAeropuertoDestino() {
        return aeropuertoDestino;
    }

    public void setAeropuertoDestino(Aeropuerto aeropuertoDestino) {
        this.aeropuertoDestino = aeropuertoDestino;
    }

    public LocalDateTime getHoraRealLlegadaDestino() {
        return horaRealLlegadaDestino;
    }

    public void setHoraRealLlegadaDestino(LocalDateTime horaRealLlegadaDestino) {
        this.horaRealLlegadaDestino = horaRealLlegadaDestino;
    }

    public LocalDateTime getHoraEstimadaLlegada() {
        return horaEstimadaLlegada;
    }

    public void setHoraEstimadaLlegada(LocalDateTime horaEstimadaLlegada) {
        this.horaEstimadaLlegada = horaEstimadaLlegada;
    }

    public double getDistanciaTotal() {
        return distanciaTotal;
    }

    public void setDistanciaTotal(double distanciaTotal) {
        this.distanciaTotal = distanciaTotal;
    }

    public double getDistanciaRecorrida() {
        return distanciaRecorrida;
    }

    public void setDistanciaRecorrida(double distanciaRecorrida) {
        this.distanciaRecorrida = distanciaRecorrida;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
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
    @Override
    public String toString() {
        return "Envio{" +
                "idEnvio=" + idEnvio +
                ", numeroTracking='" + numeroTracking + '\'' +
                ", codigo='" + codigo + '\'' +
                ", numeroPaquetes=" + numeroPaquetes +
                ", aeropuertoOrigen=" + aeropuertoOrigen.getCodigo() +
                ", horaRealSalidaOrigen=" + horaRealSalidaOrigen.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) +
                ", aeropuertoDestino=" + aeropuertoDestino.getCodigo() +
                ", horaRealLlegadaDestino=" + (horaRealLlegadaDestino != null ? horaRealLlegadaDestino.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "null") +
                ", horaEstimadaLlegada=" + (horaEstimadaLlegada != null ? horaEstimadaLlegada.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "null") +
                ", distanciaTotal=" + distanciaTotal +
                ", distanciaRecorrida=" + distanciaRecorrida +
                ", estado='" + estado + '\'' +
                ", activo=" + activo +
                ", interContinental=" + interContinental +
                ", horaCreacion=" + (horaCreacion != null ? horaCreacion.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "null") +
                '}';
    }

    public List<Vuelo> getVuelos() {
        return vuelos;
    }

    public void setVuelos(List<Vuelo> vuelos) {
        this.vuelos = vuelos;
    }

    public void actualizarHoraRealLlegadaUltimoVuelo(){
        if(vuelos == null){
            return;
        }
        Vuelo ultimoVuelo = vuelos.get(vuelos.size()-1);
        setHoraRealLlegadaDestino(ultimoVuelo.getHoraLlegada());
    }

    public LocalDateTime calcularMaxHoraLlegada(SistemaVuelos sistemaVuelos){
        if(this.interContinental){
            this.horaEstimadaLlegada = this.horaRealSalidaOrigen.plusDays(2);
        }else{
            this.horaEstimadaLlegada = this.horaRealSalidaOrigen.plusDays(1);
        }
        int diferenciaHorariaOrigen = Integer.parseInt(sistemaVuelos.getAeropuertos().get(aeropuertoOrigen.getIdAeropuerto()-1).getHorario());
        int diferenciaHorariaDestino = Integer.parseInt(sistemaVuelos.getAeropuertos().get(aeropuertoDestino.getIdAeropuerto()-1).getHorario());

        horaRealSalidaOrigen = horaRealSalidaOrigen.plusHours(-diferenciaHorariaOrigen);
        horaEstimadaLlegada = horaEstimadaLlegada.plusHours(-diferenciaHorariaDestino);
        return horaEstimadaLlegada;
    }
}
