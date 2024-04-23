package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pe.edu.pucp.redex.algorithm.aco.AntColonyOptimization;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import java.util.Scanner;
import java.io.FileNotFoundException;
import pe.edu.pucp.redex.algorithm.genetic2.genetic.GAPoblacion;

import java.util.ArrayList;
import java.io.File;
import java.util.Arrays;
import java.util.List;


@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);

		int numHormigas = 10;
		double alpha = 1.0;
		double beta = 1;
		double evaporacion = 0.1;
		AntColonyOptimization aco = new AntColonyOptimization(numHormigas, alpha, beta, evaporacion);
		List<int[]> mejorRuta = aco.encontrarMejoresRutas(1,3,10,10);

		for(int i=0;i<mejorRuta.size();i++){
			System.out.println("Mejor ruta encontrada: " + Arrays.toString(mejorRuta.get(i)) );
			System.out.println("Distancia: " + aco.calcularFitness(mejorRuta.get(i)));
		}


	}
}
