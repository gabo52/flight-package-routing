package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
<<<<<<< Updated upstream
=======
import org.springframework.boot.autoconfigure.couchbase.CouchbaseProperties;
import pe.edu.pucp.redex.algorithm.aco.ACO;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileNotFoundException;
import java.util.List;

>>>>>>> Stashed changes

@SpringBootApplication
public class SpringbootBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);
<<<<<<< Updated upstream
=======

		String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt";
		String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v3.txt";
		String pathEnvios = "src/main/java/pe/edu/pucp/redex/data/consolidado03012024.txt";

/*		SistemaVuelos sistemaVuelos = new SistemaVuelos();
		sistemaVuelos.cargarDatos(pathAeropuertos, pathVuelos); // Se guardan los vuelos y los aeropuertos en el sistema de vuelos
		ArrayList<Envio> envios = LectorArchivos.LeerEnvios(pathEnvios,sistemaVuelos.getAeropuertos());

		ACO.procesarEnvios(sistemaVuelos,envios);*/

		//Para exp. num
		StringBuilder duraciones = new StringBuilder();
		for (int i = 1; i <= 30; i++) {
			LocalDateTime inicio = LocalDateTime.now();

			SistemaVuelos sistemaVuelos = new SistemaVuelos();
			sistemaVuelos.cargarDatos(pathAeropuertos, pathVuelos); // Se guardan los vuelos y los aeropuertos en el sistema de vuelos
			ArrayList<Envio> envios = LectorArchivos.LeerEnvios(pathEnvios, sistemaVuelos.getAeropuertos());

			ACO.procesarEnvios(sistemaVuelos, envios);

			LocalDateTime fin = LocalDateTime.now();
			Duration duracion = Duration.between(inicio, fin);
			long segundos = duracion.getSeconds();

			duraciones.append(segundos);
			if (i < 30) {
				duraciones.append(", "); // Agregar coma solo si no es la última ejecución
			}
		}

		// Escribir las duraciones en un archivo de texto
		try {
			FileWriter writer = new FileWriter("duracion_ejecuciones.txt");
			writer.write(duraciones.toString());
			writer.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
>>>>>>> Stashed changes
	}

}
