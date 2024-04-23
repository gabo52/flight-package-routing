package pe.edu.pucp.redex.algorithm.aco;

import java.util.*;
import java.util.stream.Collectors;

public class AntColonyOptimization {
    private double[][] distancias = {
            {Double.MAX_VALUE, 692.2, 1025.7, 3682.5, 1888.3, 2448.2, 4250.7, 4666.1, 3782.8, 4788.2, 9983.3, 9419.3, 9671.7, 8805.8, 10375.4, 10267.3, 9493.1, 9650.0, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {692.2, Double.MAX_VALUE, 1714.6, 3783.6, 1356.3, 2158.8, 3808.9, 4377.7, 3600.5, 4526.0, 10671.9, 10108.8, 10363.8, 9496.6, 10561.9, 10579.4, 10184.8, 10341.9, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {1025.7, 1714.6, Double.MAX_VALUE, 3615.3, 2753.1, 3018.1, 4908.6, 5102.2, 4115.5, 5183.1, 8957.9, 8417.4, 8655.8, 7799.0, 9382.6, 9243.1, 8482.7, 8629.1, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {3682.5, 3783.6, 3615.3, Double.MAX_VALUE, 3176.7, 2165.0, 3009.5, 2327.2, 1442.5, 2258.8, 9410.8, 9596.2, 9541.8, 8997.5, 10538.6, 9747.2, 9509.1, 9378.7, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {1888.3, 1356.3, 2753.1, 3176.7, Double.MAX_VALUE, 1083.2, 2461.9, 3137.8, 2528.5, 3310.5, 11453.9, 11093.0, 11271.0, 10463.6, 12075.2, 11766.3, 11127.2, 11206.5, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {2448.2, 2158.8, 3018.1, 2165.0, 1083.2, Double.MAX_VALUE, 1894.8, 2230.0, 1472.1, 2369.6, 11043.2, 10898.1, 10987.1, 10265.9, 11887.9, 11371.6, 11088.7, 10881.0, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {4250.7, 3808.9, 4908.6, 3009.5, 2461.9, 1894.8, Double.MAX_VALUE, 1147.0, 1571.3, 1366.7, 12419.5, 12522.6, 12518.5, 11903.7, 13491.8, 12755.9, 12463.3, 12368.9, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {4666.1, 4377.7, 5102.2, 2327.2, 3137.8, 2230.0, 1147.0, Double.MAX_VALUE, 1039.6, 220.6, 11605.9, 11903.4, 11814.4, 11313.9, 12826.2, 11939.5, 11801.4, 11634.0, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {3782.8, 3600.5, 4115.5, 1442.5, 2528.5, 1472.1, 1571.3, 1039.6, Double.MAX_VALUE, 1076.9, 10852.6, 11017.0, 10978.8, 10410.1, 11969.4, 11188.9, 10939.2, 10819.1, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {4788.2, 4526.0, 5183.1, 2258.8, 3310.5, 2369.6, 1366.7, 220.6, 1076.9, Double.MAX_VALUE, 11462.4, 11797.9, 11692.3, 11216.0, 12708.6, 11794.6, 11687.8, 11506.2, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {9983.3, 10671.9, 8957.9, 9410.8, 11453.9, 11043.2, 12419.5, 11605.9, 10852.6, 11462.4, Double.MAX_VALUE, 1330.6, 784.8, 1572.3, 1517.3, 336.4, 1054.0, 563.9, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {9419.3, 10108.8, 8417.4, 9596.2, 11093.0, 10898.1, 12522.6, 11903.4, 11017.0, 11797.9, 1330.6, Double.MAX_VALUE, 546.7, 633.2, 990.6, 1330.8, 281.6, 784.4, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {9671.7, 10363.8, 8655.8, 9541.8, 11271.0, 10987.1, 12518.5, 11814.4, 10978.8, 11692.3, 784.8, 546.7, Double.MAX_VALUE, 924.9, 1025.2, 804.2, 277.9, 266.0, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {8805.8, 9496.6, 7799.0, 8997.5, 10463.6, 10265.9, 11903.7, 11313.9, 10410.1, 11216.0, 1572.3, 633.2, 924.9, Double.MAX_VALUE, 1623.8, 1697.8, 696.6, 1029.0, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {10375.4, 10561.9, 9382.6, 10538.6, 12075.2, 11887.9, 13491.8, 12826.2, 11969.4, 12708.6, 1517.3, 990.6, 1025.2, 1623.8, Double.MAX_VALUE, 1289.2, 1030.2, 1244.1, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {10267.3, 10579.4, 9243.1, 9747.2, 11766.3, 11371.6, 12755.9, 11939.5, 11188.9, 11794.6, 336.4, 1330.8, 804.2, 1697.8, 1289.2, Double.MAX_VALUE, 1080.2, 675.7, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {9493.1, 10184.8, 8482.7, 9509.1, 11127.2, 11088.7, 12463.3, 11801.4, 10939.2, 11687.8, 1054.0, 281.6, 277.9, 696.6, 1029.0, 1080.2, Double.MAX_VALUE, 502.9, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {9650.0, 10341.9, 8629.1, 9378.7, 11206.5, 10881.0, 12368.9, 11634.0, 10819.1, 11506.2, 563.9, 784.4, 266.0, 1030.2, 1244.1, 675.7, 502.9, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE},
            {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE}
    };


    private int numCiudades; // Número de ciudades (puntos)
    private int numHormigas; // Número de hormigas
    private double[][] feromonas; // Matriz de feromonas en las aristas
    private double alpha; // Peso de la feromona
    private double beta; // Peso de la distancia
    private double evaporacion; // Tasa de evaporación de la feromona
    private Random rand;

    public AntColonyOptimization(int numHormigas, double alpha, double beta, double evaporacion) {
        this.numCiudades = distancias.length;
        this.numHormigas = numHormigas;
        this.feromonas = new double[this.numCiudades][this.numCiudades];
        this.alpha = alpha;
        this.beta = beta;
        this.evaporacion = evaporacion;
        this.rand = new Random();
        inicializarFeromonas();
    }

    private void inicializarFeromonas() {
        for (int i = 0; i < numCiudades; i++) {
            for (int j = 0; j < numCiudades; j++) {
                feromonas[i][j] = 1.0; // Inicializar todas las aristas con una cantidad de feromona inicial
            }
        }
    }

    public List<int[]> encontrarMejoresRutas(int ciudadInicial, int ciudadDestino,int numMejoresRutas,int iteraciones) {


        List<int[]> mejoresRutas = new ArrayList<>(numMejoresRutas);
        PriorityQueue<int[]> colaMejoresRutas = new PriorityQueue<>(numMejoresRutas, Comparator.comparingDouble(this::calcularFitness));
        //Agregar iteraciones
        for(int i=0;i<iteraciones;i++){
            optimizar(mejoresRutas, ciudadInicial,ciudadDestino,numMejoresRutas,colaMejoresRutas);
        }
        int i=0;
        while (!colaMejoresRutas.isEmpty() && i < numMejoresRutas) {
            int []mejorRuta = colaMejoresRutas.poll();
            mejoresRutas.add(mejorRuta);
            actualizarFeromonas(mejorRuta, calcularFitness(mejorRuta));
            i++;
        }
        return mejoresRutas;
    }

    public void optimizar(List<int[]> mejoresRutas,int ciudadInicial, int ciudadDestino,int numMejoresRutas,
                          PriorityQueue<int[]> colaMejoresRutas){
        for (int ant = 0; ant < numHormigas; ant++) {
            Ant hormiga = new Ant(ciudadInicial);

            while (!hormiga.rutaCompleta(ciudadDestino)) {
                int siguienteCiudad = hormiga.seleccionarSiguienteCiudad(feromonas,distancias,alpha,beta);
                if (siguienteCiudad == -1) {
                    break; // No hay más ciudades disponibles para visitar
                }
                hormiga.mover(siguienteCiudad);
            }
            int []auxHormiga = hormiga.getRuta().stream().mapToInt(Integer::intValue).toArray();
            colaMejoresRutas.offer(auxHormiga);
        }
    }

    public double calcularFitness(int[] ruta) {
        double duracionTotal = 0;
        for (int i = 0; i < ruta.length - 1; i++) {
            int ciudadOrigen = ruta[i];
            int ciudadDestino = ruta[i + 1];
            duracionTotal += distancias[ciudadOrigen][ciudadDestino]; // Utilizar la duración de vuelo como fitness
        }
        return duracionTotal;
    }

    private void actualizarFeromonas(int[] ruta, double distanciaRuta) {
        for (int i = 0; i < ruta.length - 1; i++) {
            int ciudadOrigen = ruta[i];
            int ciudadDestino = ruta[i + 1];
            feromonas[ciudadOrigen][ciudadDestino] = (1.0 - evaporacion) * feromonas[ciudadOrigen][ciudadDestino] +
                    evaporacion / distanciaRuta;
            feromonas[ciudadDestino][ciudadOrigen] = feromonas[ciudadOrigen][ciudadDestino];
        }
    }

    /*public int seleccionarSiguienteCiudad(double[][] feromonas, double[][] distancias, int ciudadActual) {
        double[] probabilidades = new double[distancias.length];
        double suma = 0;
        SistemaVuelos test = new SistemaVuelos();

        for (int ciudad = 0; ciudad < distancias.length; ciudad++) {
            if (ciudad != ciudadActual && test.verificarDisponibilidadVuelo(ciudadActual, ciudad)) {
                double f1 = Math.pow(feromonas[ciudadActual][ciudad], alpha);
                double f2 = Math.pow(1.0 / distancias[ciudadActual][ciudad], beta);
                probabilidades[ciudad] = f1 * f2;
                suma += probabilidades[ciudad];
            }
        }

        if (suma == 0) {
            return -1; // No hay más ciudades disponibles para visitar
        }

        for (int ciudad = 0; ciudad < distancias.length; ciudad++) {
            probabilidades[ciudad] /= suma;
        }

        double seleccion = rand.nextDouble();
        double acumulador = 0;

        for (int ciudad = 0; ciudad < distancias.length; ciudad++) {
            acumulador += probabilidades[ciudad];
            if (acumulador >= seleccion) {
                return ciudad;
            }
        }
        return -1; // Esto no debería ocurrir
    }*/
}


