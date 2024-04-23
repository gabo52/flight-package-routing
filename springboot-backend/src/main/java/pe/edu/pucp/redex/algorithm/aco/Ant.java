package pe.edu.pucp.redex.algorithm.aco;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Random;

public class Ant {
    private int ciudadInicial;
    private LocalDateTime horaInicial;
    private int ciudadActual;
    private ArrayList<Integer> ruta;
    private ArrayList<int[]> vuelos;
    private Random rand;

    public Ant(int ciudadInicial) {
        this.ciudadInicial = ciudadInicial;
        this.ciudadActual = ciudadInicial;
        this.ruta = new ArrayList<>();
        this.ruta.add(ciudadInicial);
        this.vuelos = new ArrayList<int[]>();
        this.rand = new Random();
        this.horaInicial = LocalDateTime.now(); // Inicializar la hora de partida
    }

    public void mover(int siguienteCiudad) {
        // Agregar el vuelo correspondiente a la ruta
        vuelos.add(new int[]{ciudadActual, siguienteCiudad});
        ruta.add(siguienteCiudad);
        ciudadActual = siguienteCiudad;
    }

    public ArrayList<Integer> getRuta() {
        return ruta;
    }

    public int getCiudadActual() {
        return ciudadActual;
    }


    public boolean haVisitado(int ciudad) {
        return ruta.contains(ciudad);
    }

    public boolean rutaCompleta(int ciudadDestino) {
        return ciudadActual == ciudadDestino;
    }

    public int seleccionarSiguienteCiudad(double[][] feromonas, double[][] distancias, double alpha, double beta) {
        double[] probabilidades = new double[distancias.length];
        double suma = 0;

        for (int ciudad = 0; ciudad < distancias.length; ciudad++) {
            if (!ruta.contains(ciudad)) {
                // Hacer funcion que revise los numeros de vuelos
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
    }
}
