package pe.edu.pucp.redex.algorithm.genetic;

import pe.edu.pucp.redex.model.Vuelo;

public class Gen {
    private Vuelo vuelo;

    public Gen(Vuelo vuelo) {
        this.vuelo = vuelo;
    }

    public Vuelo getVuelo() {
        return vuelo;
    }

    public void setVuelo(Vuelo vuelo) {
        this.vuelo = vuelo;
    }

    double distancia(final Gen gen){
        return 0;
    }

    @Override
    public String toString(){
        return vuelo.getAeropuertoOrigen().getNombre() + " - " + vuelo.getAeropuertoDestino().getNombre() + "\n";
    }
}
