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
		// Leer vuelos desde el archivo
		//ArrayList<Vuelo> vuelos = lectorArchivos.LeerVuelos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
		ArrayList<Aeropuerto> aeropuertos = lectorArchivos.LeerAeropuertos("src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt");
		ArrayList<Vuelo> vuelos = lectorArchivos.LeerPlanesVuelo("src/main/java/pe/edu/pucp/redex/data/Planes.vuelo.v1.incompleto.txt");
		ArrayList<SolicitudEnvio> solicitudesEnvios;
<<<<<<< HEAD
		ArrayList<Vuelo> vuelos = new ArrayList<>();
=======

		if (aeropuertos != null) {
			for (Aeropuerto aero : aeropuertos) {
				System.out.println(aero.getCodigo() + " " + aero.getLatitud() + " " + " " + aero.getLongitud() );
			}
		}
		if(vuelos != null){
			for(Vuelo vuelo : vuelos){
				System.out.println(vuelo.getHoraLlegadaDestino()+ "  " + vuelo.getHoraSalidaOrigen());
			}
		}
		//ArrayList<Vuelo> vuelos;
>>>>>>> 244052208a03ae470c22bb0b56e6ec10caa25b0e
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
