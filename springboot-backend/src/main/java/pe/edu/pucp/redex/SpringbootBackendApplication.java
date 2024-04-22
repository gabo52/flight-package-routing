package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pe.edu.pucp.redex.algorithm.aco.AntColonyOptimization;
import pe.edu.pucp.redex.algorithm.genetic2.genetic.GAPoblacion;

import java.util.Arrays;


@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);

		int numHormigas = 10;
		double alpha = 1.0;
		double beta = 2.0;
		double evaporacion = 0.1;
		AntColonyOptimization aco = new AntColonyOptimization(numHormigas, alpha, beta, evaporacion);
		int []mejorRuta = aco.encontrarRuta(1,3);

		System.out.println("Mejor ruta encontrada: " + Arrays.toString(mejorRuta));
	}
}
