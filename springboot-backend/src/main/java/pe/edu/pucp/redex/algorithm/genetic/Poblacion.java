package pe.edu.pucp.redex.algorithm.genetic;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Poblacion {
    private ArrayList<Cromosoma> poblacion;
    private int initialSize;


    public Poblacion(ArrayList<Gen> points,
                     int initialSize) {
        this.poblacion = init(points, initialSize);
        this.initialSize = initialSize;
    }

    Cromosoma getAlpha(){
        return this.poblacion.get(0);
    }

    ArrayList<Cromosoma> init (ArrayList<Gen> points, int initialSize){
        ArrayList<Cromosoma> primeraPoblacion = new ArrayList<>();
        for(int i=0; i<initialSize;i++){
            // Adaptarlo para nuestro caso
            Cromosoma cromosoma = Cromosoma.crear("SKBO", "SEQM");
            primeraPoblacion.add(cromosoma);
        }
        return primeraPoblacion;
    }

    public void update(){
        doCrossOver();
        //TODO
        doMutation();
        doSpawn();
        doSelection();
    }


    void doSelection(){
        this.poblacion.sort(Comparator.comparingDouble(Cromosoma::calcularDistancia));
        this.poblacion = (ArrayList<Cromosoma>) this.poblacion.stream().limit(this.initialSize).collect(Collectors.toList());
    }


    // TODO
    // escoger un nuevo vuelo, la idea es que los vuelos esten concatenados y sean consecutivos
    void doSpawn(){
        IntStream.range(0,1000).forEach(e -> this.poblacion.add(Cromosoma.crear("SKBO", "SEQM")));
    }

    void doMutation(){
        ArrayList<Cromosoma> nuevaPoblacion = new ArrayList<>();
        for(int i=0; i<this.poblacion.size()/10;i++){
            Cromosoma mutacion = this.poblacion.get(
                    Utils.randomIndex(this.poblacion.size())
            ).mutar();
            nuevaPoblacion.add(mutacion);
        }
        this.poblacion.addAll(nuevaPoblacion);
    }

    private void doCrossOver(){
        ArrayList<Cromosoma> nuevaPoblacion = new ArrayList<Cromosoma>();
        for(Cromosoma cromosoma: this.poblacion){
            Cromosoma compa = getCrossOverPartner(cromosoma);
            nuevaPoblacion.addAll(cromosoma.crossOver(compa));
        }
        this.poblacion.addAll(nuevaPoblacion);
    }

    private Cromosoma getCrossOverPartner(Cromosoma cromosoma) {
        Cromosoma partner = this.poblacion.get(Utils.randomIndex(this.poblacion.size()));
        while(cromosoma == partner){
            partner = this.poblacion.get(Utils.randomIndex(this.poblacion.size()));
        }
        return partner;
    }

}
