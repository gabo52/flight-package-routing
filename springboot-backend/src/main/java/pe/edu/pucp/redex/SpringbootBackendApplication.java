package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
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

		ArrayList<Aeropuerto> aeropuertos;
		ArrayList<SolicitudEnvio> solicitudesEnvios;
		ArrayList<Vuelo> vuelos = new ArrayList<>();
		//Lectura Aeropuertos

		//Lectura Vuelos

		//Lecturas de envios(Hardcodear)

		//Ordenamos envios


		//Algoritmo
		Utils utils = new Utils(vuelos);
		Poblacion poblacion = new Poblacion(utils.VUELOS,9000);
		for(int i=0; i<500; i++){
			poblacion.update();
		}
	}
}
