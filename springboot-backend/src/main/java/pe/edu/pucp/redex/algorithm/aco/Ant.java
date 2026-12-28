package pe.edu.pucp.redex.algorithm.aco;

import pe.edu.pucp.redex.model.Aeropuerto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Ant {
    private List<Vuelo> vuelos;

    private Vuelo vueloActual;

    private List<Integer> ruta;
    int current;

    public Ant(Ant ant) {
        this.vuelos = ant.vuelos;
        this.vueloActual = ant.vueloActual;
        this.ruta = ant.ruta;
        this.current = ant.current;
    }

    public Ant(int ciudadInicial) {
        ruta = new ArrayList<>();
        vuelos = new ArrayList<>();

        ruta.add(ciudadInicial);
        current = ciudadInicial;
        vueloActual = null;
    }

    public int getCurrent() {
        return current;
    }

    public List<Vuelo> getVuelos() {
        return vuelos;
    }



    public void mover(int siguienteCiudad) {
        ruta.add(siguienteCiudad);
        current = siguienteCiudad;
    }

    public void viajar(Vuelo vuelo) {
        int destino = vuelo.getDestino();
        ruta.add(destino);
        current = destino;
        vuelos.add(vuelo);
        vueloActual = vuelo;
    }

    public boolean rutaCompleta(int ciudadDestino) {
        return ruta.contains(ciudadDestino);
    }

    public List<Integer> getRuta() {
        return ruta;
    }

    public Vuelo getVueloActual(){
        return  vueloActual;
    }

    public void imprimirRuta(SistemaVuelos sistemaVuelos){
        int i=0;
        String[] aeropuertos = sistemaVuelos.getCodigosAeropuertos();
        for(Vuelo vuelo: vuelos){
            System.out.println("Vuelo nro "+i+" ");
            System.out.println("Desde "+ aeropuertos[vuelo.getOrigen()] + " hacia "+ aeropuertos[vuelo.getDestino()]);
            LocalDateTime horaSalida = vuelo.getHoraSalida();
            LocalDateTime horaLlegada = vuelo.getHoraLlegada();
            System.out.println("Hora de salida: "+ horaSalida.getHour() + ":"+horaSalida.getMinute());
            System.out.println("Hora de llegada: "+ horaLlegada.getHour() + ":"+horaLlegada.getMinute());
            System.out.println("Duracion: "+ vuelo.getDuracion());
            i++;
            if(vuelo.getDestino()==vueloActual.getDestino()){
                break;
            }
        }
    }

    public void cargarPaquetesEnVuelos(int cantPaquetes){
        for(int i=0; i<vuelos.size();i++){
            Vuelo vueloHormiga = vuelos.get(i);
            int capacidadDisponibleActual = vueloHormiga.getCapacidadDisponible();
            vueloHormiga.setCapacidadDisponible(capacidadDisponibleActual-cantPaquetes);
        }
    }

    public void cargarPaquetesEnAeropuertos(int cantPaquetes, SistemaVuelos sistemaVuelos, LocalDateTime horaDespacho){
        LocalDateTime ultimaHoraLlegada = horaDespacho;
        for(int i=0; i<vuelos.size();i++){
            Aeropuerto aeropuerto = sistemaVuelos.getAeropuertos().get(vuelos.get(i).getOrigen()-1);
            LocalDateTime horaSalida = vuelos.get(i).getHoraSalida();
            aeropuerto.registrarAlmacenamiento(ultimaHoraLlegada,horaSalida,cantPaquetes);
            ultimaHoraLlegada = vuelos.get(i).getHoraLlegada();
        }
        if (!vuelos.isEmpty()) {
            Aeropuerto aeropuertoDestino = sistemaVuelos.getAeropuertos().get(vueloActual.getDestino() - 1);
            aeropuertoDestino.registrarAlmacenamiento(ultimaHoraLlegada, ultimaHoraLlegada.plusHours(ACO.HORAS_EN_DESTINO), cantPaquetes);
        }
    }
}
