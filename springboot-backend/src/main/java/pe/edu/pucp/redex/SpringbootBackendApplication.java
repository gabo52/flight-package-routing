package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pe.edu.pucp.redex.algorithm.aco.AntColonyOptimization;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import java.util.Scanner;
import java.io.FileNotFoundException;
import pe.edu.pucp.redex.algorithm.genetic2.genetic.GAPoblacion;

import java.io.File;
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
///////////////////////////////////
		SistemaVuelos sistemaVuelos = new SistemaVuelos();
		String path = "src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt";

		try {
			File file = new File(path);
			Scanner scanner = new Scanner(file);

			while (scanner.hasNextLine()) {
				String data = scanner.nextLine();
				sistemaVuelos.agregarVuelo(data);
			}
			scanner.close();

			sistemaVuelos.imprimirVuelos();

		} catch (FileNotFoundException e) {
			System.out.println("Archivo no encontrado. " + path);
			e.printStackTrace();
		}
		sistemaVuelos.imprimirVuelosDesde("SKBO");
		sistemaVuelos.imprimirVuelosHacia("SEQM");

		int[][] medianas = sistemaVuelos.calcularMatrizMedianas();

		// Imprimir la matriz de medianas
		for (int i = 0; i < medianas.length; i++) {
			for (int j = 0; j < medianas[i].length; j++) {
				//System.out.print(medianas[i][j] + " ");
				System.out.printf("%4d ", medianas[i][j]);
			}
			System.out.println();
		}
	}
}
