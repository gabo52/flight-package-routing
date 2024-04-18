package pe.edu.pucp.redex.algorithm.genetic;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;

public class Gen {
    private Aeropuerto aeropuerto;

    public Gen(Aeropuerto aeropuerto) {
        this.aeropuerto = aeropuerto;
    }

    public Aeropuerto getAeropuerto() {
        return aeropuerto;
    }

    public void setAeropuerto(Aeropuerto aeropuerto) {
        this.aeropuerto = aeropuerto;
    }

    double distancia(final Gen gen){
        return 0;
    }

    @Override
    public String toString(){
        return aeropuerto.getNombre() + " - " + aeropuerto.getNombre() + "\n";
    }
}
