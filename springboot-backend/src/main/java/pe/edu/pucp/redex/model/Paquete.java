package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name="Paquete", indexes = @Index(name = "ix_paquete_envio", columnList = "id_envio"))
public class Paquete {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_paquete")
    private int idPaquete;
    @Column(name="numero_tracking")
    private String numeroTracking;
    @ManyToOne()
    @JoinColumn(name = "id_aeropuerto_origen")
    private Aeropuerto aeropuertoOrigen;
    @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "id_envio")
    private Envio envio;
    @ManyToOne()
    @JoinColumn(name = "id_aeropuerto_destino")
    private Aeropuerto aeropuertoDestino;
    @Column(name="hora_GMT_salida_origen", columnDefinition = "DATETIME")
    private LocalDateTime horaRealSalidaOrigen;
    @Column(name="hora_GMT_llegada_destino")
    private LocalDateTime horaRealLlegadaDestino;
    @Column(name="hora_GMT_maxima_llegada")
    private LocalDateTime horaMaximaLlegada;
    @Column(name = "estado")
    private String estado;
    @Column(name="intercontinental")
    private boolean interContinental;
    @Column(name="horaCreacion")
    private LocalDateTime horaCreacion;
    @Column(name="numPaquete")
    private int numPaquete;
    @Column(name="activo")
    private boolean activo = true;

    @ManyToMany
    @JoinTable(
            name = "paquete_x_vuelo",
            joinColumns = @JoinColumn(name = "id_paquete"),
            inverseJoinColumns = @JoinColumn(name = "id_vuelo"),
            indexes = @Index(name = "ix_paquete_x_vuelo_paquete", columnList = "id_paquete")
    )
    private List<Vuelo> vuelos;



    public Paquete(int idPaquete, String numeroTracking, Aeropuerto aeropuertoOrigen, Envio envio,
                   Aeropuerto aeropuertoDestino, LocalDateTime horaRealSalidaOrigen, LocalDateTime horaRealLlegadaDestino,
                   LocalDateTime horaMaximaLlegada, String estado, boolean interContinental, LocalDateTime horaCreacion,
                   int numPaquete, boolean activo) {
        this.idPaquete = idPaquete;
        this.numeroTracking = numeroTracking;
        this.aeropuertoOrigen = aeropuertoOrigen;
        this.envio = envio;
        this.aeropuertoDestino = aeropuertoDestino;
        this.horaRealSalidaOrigen = horaRealSalidaOrigen;
        this.horaRealLlegadaDestino = horaRealLlegadaDestino;
        this.horaMaximaLlegada = horaMaximaLlegada;
        this.estado = estado;
        this.interContinental = interContinental;
        this.horaCreacion = horaCreacion;
        this.numPaquete = numPaquete;
        this.activo = activo;
    }

    public Paquete() {

    }

    public Paquete(Paquete paquete, Envio envio) {
        this.aeropuertoOrigen = paquete.getAeropuertoOrigen();
        this.envio = envio;
        this.aeropuertoDestino = paquete.getAeropuertoDestino();
        this.horaRealSalidaOrigen = paquete.getHoraRealSalidaOrigen();
        this.horaRealLlegadaDestino = paquete.getHoraRealLlegadaDestino();
        this.horaMaximaLlegada = paquete.getHoraMaximaLlegada();
        this.estado = paquete.getEstado();
        this.interContinental = paquete.isInterContinental();
        this.horaCreacion = paquete.getHoraCreacion();
        this.activo = paquete.isActivo();
        this.numeroTracking = null;
    }

    public int getNumPaquete() {
        return numPaquete;
    }

    public void setNumPaquete(int numPaquete) {
        this.numPaquete = numPaquete;
    }

    public int getIdPaquete() {
        return idPaquete;
    }

    public void setIdPaquete(int idPaquete) {
        this.idPaquete = idPaquete;
    }

    public String getNumeroTracking() {
        return numeroTracking;
    }

    public void setNumeroTracking(String numeroTracking) {
        this.numeroTracking = numeroTracking;
    }

    public Aeropuerto getAeropuertoOrigen() {
        return aeropuertoOrigen;
    }

    public void setAeropuertoOrigen(Aeropuerto aeropuertoOrigen) {
        this.aeropuertoOrigen = aeropuertoOrigen;
    }

    public Envio getEnvio() {
        return envio;
    }

    public void setEnvio(Envio envio) {
        this.envio = envio;
    }

    public Aeropuerto getAeropuertoDestino() {
        return aeropuertoDestino;
    }

    public void setAeropuertoDestino(Aeropuerto aeropuertoDestino) {
        this.aeropuertoDestino = aeropuertoDestino;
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

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void cargarDatosDesdeEnvio(Envio envio,int index){
        setAeropuertoOrigen(envio.getAeropuertoOrigen());
        setAeropuertoDestino(envio.getAeropuertoDestino());
        setHoraRealLlegadaDestino(envio.getHoraRealLlegadaDestino());
        setHoraRealSalidaOrigen(envio.getHoraRealSalidaOrigen());
        setHoraMaximaLlegada(envio.getHoraMaximaLlegada());
        setEstado(envio.getEstado());
        setInterContinental(envio.isInterContinental());
        setHoraCreacion(envio.getHoraCreacion());
        setNumPaquete(index);
        setActivo(true);
    }

    public List<Vuelo> getVuelos() {
        return vuelos;
    }

    public void setVuelos(List<Vuelo> vuelos) {
        this.vuelos = vuelos;
    }
}
