package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.couchbase.CouchbaseProperties;
import pe.edu.pucp.redex.algorithm.aco.ACO;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileNotFoundException;
import java.util.List;


@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);

		String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt";
		String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/Pruebas/planes_vuelo.v3_Prueba1.txt";
		String pathEnvios = "src/main/java/pe/edu/pucp/redex/data/Pruebas/pack_enviado_EBCI_Prueba1.txt";


		ArrayList<Aeropuerto> aeropuertos = LectorArchivos.LeerAeropuertos(pathAeropuertos);
		SistemaVuelos sistemaVuelos = new SistemaVuelos();
		sistemaVuelos.cargarVuelosDesdeArchivo(pathVuelos, aeropuertos);
		ArrayList<Envio> envios = LectorArchivos.LeerEnvios(pathEnvios,aeropuertos);

		ACO.procesarEnvios(sistemaVuelos,envios);
	}
}
