package pe.edu.pucp.redex.algorithm.aco;

import java.util.ArrayList;
import java.util.Random;

public class AntColonyOptimization {
    private double[][] distancias;
    private int numCiudades; // Número de ciudades (puntos)
    private int numHormigas; // Número de hormigas
    private double[][] feromonas; // Matriz de feromonas en las aristas
    private double alpha; // Peso de la feromona
    private double beta; // Peso de la distancia
    private double evaporacion; // Tasa de evaporación de la feromona
    private Random rand;

    public AntColonyOptimization(int numHormigas, double alpha, double beta, double evaporacion, int numCiudades) {
        this.numCiudades = numCiudades;
        this.numHormigas = numHormigas;
        this.feromonas = new double[numCiudades][numCiudades];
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

    public int[] encontrarRuta(int ciudadInicial, int ciudadDestino) {
        int[] mejorRuta = new int[numCiudades]; // Ruta global más corta encontrada
        double mejorDistancia = Double.POSITIVE_INFINITY; // Distancia de la mejor ruta encontrada

        for (int ant = 0; ant < numHormigas; ant++) {
            ArrayList<Integer> ruta = new ArrayList<>();
            ruta.add(ciudadInicial);
            int ciudadActual = ciudadInicial;

            while (ciudadActual != ciudadDestino) {
                int siguienteCiudad = seleccionarSiguienteCiudad(ciudadActual, ruta);
                if (siguienteCiudad == -1) {
                    break; // No hay más ciudades disponibles para visitar
                }
                ruta.add(siguienteCiudad);
                ciudadActual = siguienteCiudad;
            }

            double distanciaRuta = calcularDistancia(ruta);
            if (distanciaRuta < mejorDistancia) {
                mejorDistancia = distanciaRuta;
                mejorRuta = ruta.stream().mapToInt(Integer::intValue).toArray();
            }
            actualizarFeromonas(ruta, distanciaRuta);
        }

        return mejorRuta;
    }

    private double calcularDistancia(ArrayList<Integer> ruta) {
        double distancia = 0;
        for (int i = 0; i < ruta.size() - 1; i++) {
            distancia += distancias[ruta.get(i)][ruta.get(i + 1)];
        }
        return distancia;
    }

    private void actualizarFeromonas(ArrayList<Integer> ruta, double distanciaRuta) {
        for (int i = 0; i < ruta.size() - 1; i++) {
            int ciudadOrigen = ruta.get(i);
            int ciudadDestino = ruta.get(i + 1);
            feromonas[ciudadOrigen][ciudadDestino] = (1.0 - evaporacion) * feromonas[ciudadOrigen][ciudadDestino] +
                    evaporacion / distanciaRuta;
            feromonas[ciudadDestino][ciudadOrigen] = feromonas[ciudadOrigen][ciudadDestino];
        }
    }

    private int seleccionarSiguienteCiudad(int ciudadActual, ArrayList<Integer> ruta) {
        double[] probabilidades = new double[numCiudades];
        double suma = 0;

        for (int ciudad = 0; ciudad < numCiudades; ciudad++) {
            if (!ruta.contains(ciudad)) {
                probabilidades[ciudad] = Math.pow(feromonas[ciudadActual][ciudad], alpha) *
                        Math.pow(1.0 / distancias[ciudadActual][ciudad], beta);
                suma += probabilidades[ciudad];
            }
        }

        if (suma == 0) {
            return -1; // No hay más ciudades disponibles para visitar
        }

        for (int ciudad = 0; ciudad < numCiudades; ciudad++) {
            probabilidades[ciudad] /= suma;
        }

        double seleccion = rand.nextDouble();
        double acumulador = 0;

        for (int ciudad = 0; ciudad < numCiudades; ciudad++) {
            acumulador += probabilidades[ciudad];
            if (acumulador >= seleccion) {
                return ciudad;
            }
        }

        return -1; // Esto no debería ocurrir
    }
}
