package pe.edu.pucp.redex.algorithm.genetic;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static pe.edu.pucp.redex.algorithm.genetic.Utils.randomIndex;
import static pe.edu.pucp.redex.algorithm.genetic.Utils.split;

public class Cromosoma {
    private ArrayList<Gen> cromosoma;

    public Cromosoma(ArrayList<Gen> cromosoma) {
        this.cromosoma = cromosoma;
    }

    //static Cromosoma crear(ArrayList<Gen>  points){
    static Cromosoma crear(String cori, String cdes){
        /*
        final ArrayList<Gen> genes = new ArrayList<Gen>(points);
        Collections.shuffle(genes);
        return new Cromosoma(genes);

         */
        /*
        final ArrayList<Gen> genes = new ArrayList<Gen>();
        LectorArchivos lectorArchivos = new LectorArchivos();
        ArrayList<Aeropuerto> aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
        ArrayList<Vuelo> vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);
        for (Vuelo vuelo : vuelos){
            if(vuelo.getAeropuertoOrigen().getCodigo()==cori){

            }

        }
        return new Cromosoma(genes);

         */
        return null;
    }

    @Override
    public String toString(){
        final StringBuilder builder = new StringBuilder();
        for(final Gen gen: this.cromosoma){
            builder.append(gen.toString()).append((" : "));
        }
        return builder.toString();
    }

    ArrayList<Gen> getCromosoma(){
        return this.cromosoma;
    }

    public void setCromosoma(ArrayList<Gen> cromosoma) {
        this.cromosoma = cromosoma;
    }

    public Aeropuerto obtenerUltimoAeropuerto(Cromosoma ruta){
        ArrayList<Gen> genes = ruta.getCromosoma(); // Suponiendo que tienes un método getAeropuertos en la clase Cromosoma

        if (genes != null && !genes.isEmpty()) {
            Gen ultimoGen = genes.get(genes.size() - 1);
            return ultimoGen.getAeropuerto();
        } else {
            return null;
        }
    }

    public boolean contieneAeropuerto (Aeropuerto aeropuerto){
        for(Gen gen: this.getCromosoma()){
            if(gen.equals(new Gen(aeropuerto)))return true;
        }
        return false;
    }

    public void agregarAeropuerto(Aeropuerto aeropuerto){
        ArrayList<Gen> genes =  this.getCromosoma();
        genes.add(new Gen(aeropuerto));
        this.setCromosoma(genes);
    }

    double calcularDistancia(){
        double total = 0.0f;
        for(int i=0; i<this.cromosoma.size();i++){
            total+= this.cromosoma.get(i).distancia(this.cromosoma.get(i+1));
        }
        return total;
    }

    // TODO
    //Revisar codigo y adaptar
    ArrayList<Cromosoma> crossOver(Cromosoma other){
        final ArrayList<ArrayList<Gen>> miADN = split(this.cromosoma);
        final ArrayList<ArrayList<Gen>> otroADN = split(other.cromosoma);
        ArrayList<Gen> primerCrossOver = new ArrayList<Gen>(miADN.get(0));

        for(Gen gen: otroADN.get(0)){
            if(!primerCrossOver.contains(gen)){
                primerCrossOver.add(gen);
            }
        }

        for(Gen gen: otroADN.get(0)){
            if(!primerCrossOver.contains(gen)){
                primerCrossOver.add(gen);
            }
        }
        return null;
    }

    Cromosoma mutar(){

        ArrayList<Gen> copy = new ArrayList<>(this.cromosoma);
        int indexA = randomIndex(copy.size());
        int indexB = randomIndex(copy.size());

        while(indexA==indexB){
            indexA = randomIndex(copy.size());
            indexB = randomIndex(copy.size());
        }

        Collections.swap(copy,indexA,indexB);

        return new Cromosoma(copy);
    }

}
