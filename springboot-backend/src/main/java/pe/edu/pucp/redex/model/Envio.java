package pe.edu.pucp.redex.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name="Envio", indexes = @Index(name = "ix_envio_numero_tracking", columnList = "numero_tracking"))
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

    //Para Paquetes
    @OneToMany(mappedBy = "envio")
    private List<Paquete> paquetes;

    @Column(name="hora_GMT_salida_origen", columnDefinition = "DATETIME")
    private LocalDateTime horaRealSalidaOrigen;
    @Column(name="hora_GMT_llegada_destino")
    private LocalDateTime horaRealLlegadaDestino;
    @Column(name="hora_GMT_maxima_llegada")
    private LocalDateTime horaMaximaLlegada;
    @Column(name = "estado")
    private String estado;
    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_rechazo")
    private MotivoRechazo motivoRechazo;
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
            inverseJoinColumns = @JoinColumn(name = "id_vuelo"),
            indexes = @Index(name = "ix_envio_x_vuelo_envio", columnList = "id_envio")
    )
    private List<Vuelo> vuelos;


    public Envio() {

    }

    public Envio(String numeroTracking, String codigo, int numeroPaquetes, Aeropuerto aeropuertoOrigen,
                 LocalDateTime horaRealSalidaOrigen, Aeropuerto aeropuertoDestino, LocalDateTime horaRealLlegadaDestino,
                 LocalDateTime horaMaximaLlegada, String estado,
                 boolean activo, boolean interContinental, LocalDateTime horaCreacion) {
        this.numeroTracking = numeroTracking;
        this.codigo = codigo;
        this.numeroPaquetes = numeroPaquetes;
        this.aeropuertoOrigen = aeropuertoOrigen;
        this.horaRealSalidaOrigen = horaRealSalidaOrigen;
        this.aeropuertoDestino = aeropuertoDestino;
        this.horaRealLlegadaDestino = horaRealLlegadaDestino;
        this.horaMaximaLlegada = horaMaximaLlegada;
        this.estado = estado;
        this.activo = activo;
        this.interContinental = interContinental;
        this.horaCreacion = horaCreacion;
    }

    public Envio(int idEnvio, String numeroTracking, String codigo, int numeroPaquetes, Aeropuerto aeropuertoOrigen,
                 Aeropuerto aeropuertoDestino, List<Paquete> paquetes, LocalDateTime horaRealSalidaOrigen,
                 LocalDateTime horaRealLlegadaDestino, LocalDateTime horaMaximaLlegada, String estado,
                 boolean interContinental, LocalDateTime horaCreacion, boolean activo, List<Vuelo> vuelos) {
        this.idEnvio = idEnvio;
        this.numeroTracking = numeroTracking;
        this.codigo = codigo;
        this.numeroPaquetes = numeroPaquetes;
        this.aeropuertoOrigen = aeropuertoOrigen;
        this.aeropuertoDestino = aeropuertoDestino;
        this.paquetes = paquetes;
        this.horaRealSalidaOrigen = horaRealSalidaOrigen;
        this.horaRealLlegadaDestino = horaRealLlegadaDestino;
        this.horaMaximaLlegada = horaMaximaLlegada;
        this.estado = estado;
        this.interContinental = interContinental;
        this.horaCreacion = horaCreacion;
        this.activo = activo;
        this.vuelos = vuelos;
    }

    /** Solo tiene valor si el envío está rechazado. */
    public MotivoRechazo getMotivoRechazo() {
        return motivoRechazo;
    }

    public void setMotivoRechazo(MotivoRechazo motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    public List<Paquete> getPaquetes() {
        return paquetes;
    }

    public void setPaquetes(List<Paquete> paquetes) {
        this.paquetes = paquetes;
    }

    public Envio(Envio envioBase, List<Paquete> paquetes) {
        this.codigo = envioBase.codigo;
        this.numeroPaquetes = envioBase.numeroPaquetes;
        this.aeropuertoOrigen = envioBase.aeropuertoOrigen;
        this.aeropuertoDestino = envioBase.aeropuertoDestino;
        this.horaRealSalidaOrigen = envioBase.horaRealSalidaOrigen;
        this.horaRealLlegadaDestino = envioBase.horaRealLlegadaDestino;
        this.horaMaximaLlegada = envioBase.horaMaximaLlegada;
        this.estado = envioBase.estado;
        this.interContinental = envioBase.interContinental;
        this.horaCreacion = envioBase.horaCreacion;
        this.activo = envioBase.activo;
        this.vuelos = envioBase.vuelos;

        this.paquetes = new ArrayList<>();
        for (Paquete paquete : paquetes) {
            Paquete nuevoPaquete = new Paquete(paquete, this);
            this.paquetes.add(nuevoPaquete);
        }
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
                ", horaEstimadaLlegada=" + (horaMaximaLlegada != null ? horaMaximaLlegada.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "null") +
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

    public LocalDateTime actualizarHoraRealLlegadaUltimoVuelo(){
        if(vuelos == null){
            return null;
        }
        Vuelo ultimoVuelo = vuelos.get(vuelos.size()-1);
        setHoraRealLlegadaDestino(ultimoVuelo.getHoraLlegada());
        return ultimoVuelo.getHoraLlegada();
    }

    public LocalDateTime calcularMaxHoraLlegada(SistemaVuelos sistemaVuelos){
        this.interContinental = !(Objects.equals(sistemaVuelos.getAeropuerto(aeropuertoOrigen.getIdAeropuerto()).getContinente(),
                sistemaVuelos.getAeropuerto(aeropuertoDestino.getIdAeropuerto()).getContinente()));


        if(this.interContinental){
            this.horaMaximaLlegada = this.horaRealSalidaOrigen.plusDays(2);
        }else{
            this.horaMaximaLlegada = this.horaRealSalidaOrigen.plusDays(1);
        }
        int diferenciaHorariaOrigen = Integer.parseInt(sistemaVuelos.getAeropuerto(aeropuertoOrigen.getIdAeropuerto()).getHorario());
        int diferenciaHorariaDestino = Integer.parseInt(sistemaVuelos.getAeropuerto(aeropuertoDestino.getIdAeropuerto()).getHorario());

        horaRealSalidaOrigen = horaRealSalidaOrigen.plusHours(-diferenciaHorariaOrigen);
        horaMaximaLlegada = horaMaximaLlegada.plusHours(-diferenciaHorariaDestino);
        return horaMaximaLlegada;
    }
}
