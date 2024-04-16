package pe.edu.pucp.redex.algorithm.genetic;

import java.util.ArrayList;
import java.util.Random;
import java.util.stream.IntStream;

public class Utils {
    private final static Random R = new Random(10000);


    private static ArrayList<Gen> generarData(final int numDataPoints){
        final ArrayList<Gen> data = new ArrayList<>();
        for(int i = 0; i<numDataPoints;i++){
            //data.add()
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
