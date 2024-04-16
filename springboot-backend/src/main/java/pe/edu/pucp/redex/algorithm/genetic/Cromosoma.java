package pe.edu.pucp.redex.algorithm.genetic;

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

    static Cromosoma crear(ArrayList<Gen>  points){
        final ArrayList<Gen> genes = new ArrayList<Gen>(points);
        Collections.shuffle(genes);
        return new Cromosoma(genes);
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
