package pe.edu.pucp.redex.algorithm.genetic;

import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Vuelo;

import java.util.ArrayList;
import java.util.Random;
import java.util.stream.IntStream;

public class Utils {
    private static Random R;
    public ArrayList<Gen> VUELOS;

    public Utils(ArrayList<Aeropuerto> aeropuertos) {
        R = new Random(1000);
        VUELOS = generarData(aeropuertos);
    }

    private static ArrayList<Gen> generarData(ArrayList<Aeropuerto> aeropuertos){
        final ArrayList<Gen> data = new ArrayList<>();
        for(int i = 0; i<aeropuertos.size();i++){
            //Revisar esta logica pues se inserta un vuelo aleatorio y debe ser uno consecutivo.
            Gen nuevoGen = new Gen(aeropuertos.get(randomIndex(aeropuertos.size())));
            data.add(nuevoGen);
        }
        return data;
    }
    static int randomIndex(final int limite){
        return R.nextInt(limite);
    }

    static<T> ArrayList<ArrayList<T>> split(final ArrayList<T> list){
        final ArrayList<T> first = new ArrayList<>();
        final ArrayList<T> second = new ArrayList<>();
        final int size = list.size();
        IntStream.range(0,size).forEach(i -> {
            if(i<(size+1)/2){
                first.add(list.get(i));
            }else{
                second.add(list.get(i));
            }
        });
        ArrayList<ArrayList<T>> result = new ArrayList<ArrayList<T>>();
        result.add(first);
        result.add(second);
        return result;
    }
}
