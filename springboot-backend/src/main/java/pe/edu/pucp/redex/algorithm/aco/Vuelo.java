package pe.edu.pucp.redex.algorithm.aco;

public class Vuelo {
    private int duracion;
    private int capacidadTotal;
    private int capacidadDisponible;

    private int horaSalida;
    private int horaLlegada;

    private int origen;

    private int destino;

    public Vuelo(int duracion, int capacidadTotal, int horaSalida, int horaLlegada, int origen, int destino) {
        this.duracion = duracion;
        this.capacidadTotal = capacidadTotal;
        this.horaSalida = horaSalida;
        this.horaLlegada = horaLlegada;
        this.origen = origen;
        this.destino = destino;
        this.capacidadDisponible = this.capacidadTotal;
    }

    public int getDuracion() {
        return duracion;
    }

    public int getCapacidadTotal() {
        return capacidadTotal;
    }

    public int getHoraSalida() {
        return horaSalida;
    }

    public int getHoraLlegada() {
        return horaLlegada;
    }
    @Override
    public String toString() {
        return "Duración: " + duracion + " minutos, Capacidad: " + capacidadTotal + ", Hora de salida: " + horaSalida + ", Hora de llegada: " + horaLlegada;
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

}
