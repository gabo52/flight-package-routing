package pe.edu.pucp.redex.algorithm.aco;

public class Vuelo {
    private int duracion;
    private int capacidad;
    private int horaSalida;
    private int horaLlegada;

    public Vuelo(int duracion, int capacidad, int horaSalida, int horaLlegada) {
        this.duracion = duracion;
        this.capacidad = capacidad;
        this.horaSalida = horaSalida;
        this.horaLlegada = horaLlegada;
    }

    public int getDuracion() {
        return duracion;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getHoraSalida() {
        return horaSalida;
    }

    public int getHoraLlegada() {
        return horaLlegada;
    }
    @Override
    public String toString() {
        return "Duración: " + duracion + " minutos, Capacidad: " + capacidad + ", Hora de salida: " + horaSalida + ", Hora de llegada: " + horaLlegada;
    }

}
