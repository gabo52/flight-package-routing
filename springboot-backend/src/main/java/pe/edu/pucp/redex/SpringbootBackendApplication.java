package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pe.edu.pucp.redex.algorithm.aco.ACO;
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

		SistemaVuelos app = new SistemaVuelos();

		app.agregarVuelo("SKBO-SVMI-03:34-06:18-0300");
		app.agregarVuelo("SKBO-AAAA-03:34-06:18-0300");
		//app.agregarVuelo("SKBO-SEQM-03:34-06:18-0300");
		app.agregarVuelo("SKBO-SBBR-03:34-06:18-0300");
		app.agregarVuelo("SVMI-SEQM-01:29-09:22-0320");
		app.agregarVuelo("SBBR-SEQM-08:29-16:22-0320");
		app.agregarVuelo("AAAA-SEQM-10:34-06:18-0300");

		// Código del aeropuerto de origen y destino
		int origen = app.getIndex("SKBO");
		int destino = app.getIndex("SEQM");

		// Encontrar todas las rutas usando ACO
		List<Integer> todasLasRutas = ACO.findRoute(origen, destino, app);

		// Imprimir todas las rutas encontradas
		System.out.println("Ruta:");
		for (Integer ruta : todasLasRutas) {
			System.out.print(app.getCodigoAeropuerto(ruta) + " -> ");
		}
	}
}
