package pe.edu.pucp.redex.algorithm.aco;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="Vuelo")
public class Vuelo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_vuelo")
    private int idVuelo;
    @Column(name="duracion")
    private int duracion;
    @Column(name="capacidad_total")
    private int capacidadTotal;
    @Column(name="capacidad_disponible")
    private int capacidadDisponible;
    @Column(name="hora_GMT_salida")
    private LocalDateTime horaSalida;
    @Column(name="hora_GMT_llegada")
    private LocalDateTime horaLlegada;
    @Column(name="origen")
    private int origen;
    @Column(name="destino")
    private int destino;

    @Column(name="estado")
    private String estado;

    @Column(name="activo")
    private boolean activo;

<<<<<<< HEAD
    public Vuelo(int duracion, int capacidadTotal, LocalDateTime horaSalida, LocalDateTime horaLlegada, int origen, int destino,String estado) {
=======
    @Transient
    private String estado;

    public Vuelo(int duracion, int capacidadTotal, LocalDateTime horaSalida, LocalDateTime horaLlegada, int origen, int destino) {
>>>>>>> fb4770b90190dc05b74a0ff6c80f1198091a86c9
        this.duracion = duracion;
        this.capacidadTotal = capacidadTotal;
        this.horaSalida = horaSalida;
        this.horaLlegada = horaLlegada;
        this.origen = origen;
        this.destino = destino;
        this.estado = estado;
        this.capacidadDisponible = this.capacidadTotal;
    }

    public Vuelo() {

    }

    public int getDuracion() {
        return duracion;
    }

    public int getCapacidadTotal() {
        return capacidadTotal;
    }

    public LocalDateTime getHoraSalida() {
        return horaSalida;
    }

    public LocalDateTime getHoraLlegada() {
        return horaLlegada;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void determinarEstado(LocalDateTime horaProporcionada) {
        if (horaProporcionada.isBefore(horaSalida)) {
            estado = "Planificado";
        } else if (horaProporcionada.isAfter(horaLlegada)) {
            estado = "Finalizado";
        } else {
            estado = "En Curso";
        }
    }

    public int getOrigen() {
        return origen;
    }

    public int getDestino() {
        return destino;
    }
    public int getCapacidadDisponible() {
        return capacidadDisponible;
    }

    public void setCapacidadDisponible(int capacidadDisponible) {
        this.capacidadDisponible = capacidadDisponible;
    }

    @Override
    public String toString() {
        return "Duraciónn: " + duracion + " minutos, Capacidad: " + capacidadTotal + ", Hora de salida: " + horaSalida + ", Hora de llegada: " + horaLlegada;
    }

    public int getIdVuelo() {
        return idVuelo;
    }
}
