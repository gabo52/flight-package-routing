package pe.edu.pucp.redex.algorithm.aco;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class Vuelo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idVuelo;

    private int duracion;
    private int capacidadTotal;
    private int capacidadDisponible;

    private LocalDateTime horaSalida;
    private LocalDateTime horaLlegada;

    private int origen;

    private int destino;

    public Vuelo(int duracion, int capacidadTotal, LocalDateTime horaSalida, LocalDateTime horaLlegada, int origen, int destino) {
        this.duracion = duracion;
        this.capacidadTotal = capacidadTotal;
        this.horaSalida = horaSalida;
        this.horaLlegada = horaLlegada;
        this.origen = origen;
        this.destino = destino;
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

}
