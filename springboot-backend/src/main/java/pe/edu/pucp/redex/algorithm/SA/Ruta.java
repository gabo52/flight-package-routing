package pe.edu.pucp.redex.algorithm.SA;

import pe.edu.pucp.redex.model.Vuelo;

import java.util.ArrayList;
import java.util.List;

public class Ruta {
    List<Vuelo> vuelos;

    Ruta() {
        vuelos = new ArrayList<>();
    }

    public List<Vuelo> getVuelos() {
        return vuelos;
    }

    public void setVuelos(List<Vuelo> vuelos) {
        this.vuelos = vuelos;
    }
}
