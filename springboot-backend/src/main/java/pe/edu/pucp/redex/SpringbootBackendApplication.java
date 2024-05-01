package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import pe.edu.pucp.redex.algorithm.Astar.Astar;
import pe.edu.pucp.redex.algorithm.HaversineCalculator;
import pe.edu.pucp.redex.algorithm.SA.Ruta;
import pe.edu.pucp.redex.algorithm.SA.SimulatedAnnealing;
import pe.edu.pucp.redex.algorithm.genetic.Poblacion;
import pe.edu.pucp.redex.algorithm.genetic.Utils;
import pe.edu.pucp.redex.model.*;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);
		/*

		// Leer vuelos desde el archivo
		//ArrayList<Vuelo> vuelos = lectorArchivos.LeerVuelos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
		ArrayList<Aeropuerto> aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
		ArrayList<Vuelo> vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt",aeropuertos);
		ArrayList<SolicitudEnvio> solicitudesEnvios;

		for(Vuelo vuelo : vuelos){
			vuelo.imprimirVuelo();
			System.out.println("\n");
		}
	*/
		LectorArchivos lectorArchivos = new LectorArchivos();
		ArrayList<Aeropuerto> aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");

	/*
		for(Aeropuerto aeropuerto : aeropuertos){
			System.out.println(aeropuerto.getNombre() +" "+ aeropuerto.getCodigo() +" "+ aeropuerto.getLatitud() +" "+ aeropuerto.getLongitud());
		}

	 */
		//Se busca a que aeropuerto hace referencia cada codigo (CORI, CDES)
		Aeropuerto origen = null;
		Aeropuerto destino = null;

		for (Aeropuerto aeropuerto : aeropuertos) {
			if (origen == null && aeropuerto.getCodigo().equals("SPIM")) {
				origen = aeropuerto;
			}
			else if (destino == null && aeropuerto.getCodigo().equals("SVMI")) {
				destino = aeropuerto;
			}
			if(origen!= null && destino !=null)break; //Encontró ambos valores
		}

/*
		System.out.println("Origen: " + origen.getNombre() +" "+ origen.getCodigo() +" "+ origen.getLatitud() +" "+ origen.getLongitud());
		System.out.println("Destino: " + destino.getNombre() +" "+ destino.getCodigo() +" "+ destino.getLatitud() +" "+ destino.getLongitud());
		*/
/*
		Astar astar = new Astar();

		List<Aeropuerto> escalas = astar.encontrarRuta(origen, destino, "20240427","08:30");

		System.out.println("La ruta final para este vuelo es:");
		for(Aeropuerto escala:escalas){
			System.out.print(escala.getNombre());
			if(!escala.getCodigo().equals(destino.getCodigo()))System.out.print(" -> ");
		}
 */

		//Prueba del algoritmo Simulated Annealing
		SimulatedAnnealing sa = new SimulatedAnnealing(100, 0.01, 0.95, 1000);
		Ruta mejorRuta = sa.encontrarRuta(origen, destino, 24); // Hora máxima de llegada en horas militares
		// Imprimir la mejor ruta encontrada
	}
}
