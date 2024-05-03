package pe.edu.pucp.redex.algorithm.genetic2.genetic;

import pe.edu.pucp.redex.model.Aeropuerto;

public class GAGen {
    private Aeropuerto aeropuerto;

    public GAGen(Aeropuerto aeropuerto) {
        this.aeropuerto = aeropuerto;
    }

    public GAGen() {
        this.aeropuerto = null;
    }

    public GAGen(GAGen gen){
        if(gen.getAeropuerto()==null){
            this.aeropuerto = null;
        }else{
            this.aeropuerto = new Aeropuerto(gen.getAeropuerto());
        }

    }

    public Aeropuerto getAeropuerto() {
        return aeropuerto;
    }

    public void setAeropuerto(Aeropuerto aeropuerto) {
        this.aeropuerto = aeropuerto;
    }

    double distancia(final GAGen GAGen){
        return 0;
    }

    @Override
    public String toString(){
        return aeropuerto.getNombre() + " - " + aeropuerto.getCodigo() + "\n";
    }
}
