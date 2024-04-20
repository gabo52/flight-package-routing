package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import pe.edu.pucp.redex.algorithm.HaversineCalculator;
import pe.edu.pucp.redex.algorithm.genetic.Poblacion;
import pe.edu.pucp.redex.algorithm.genetic.Utils;
import pe.edu.pucp.redex.model.*;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDateTime;
import java.util.ArrayList;

@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);
		LectorArchivos lectorArchivos = new LectorArchivos();
		// Leer vuelos desde el archivo
		//ArrayList<Vuelo> vuelos = lectorArchivos.LeerVuelos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
		ArrayList<Aeropuerto> aeropuertos = lectorArchivos.LeerAeropuertos(
				"src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
		ArrayList<Vuelo> vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);
		ArrayList<SolicitudEnvio> solicitudesEnvios;

		for(Vuelo vuelo : vuelos){
			vuelo.imprimirVuelo();
			System.out.println("\n");
		}


	}
}
