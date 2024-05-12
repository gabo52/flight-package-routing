package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pe.edu.pucp.redex.algorithm.SA.Prueba;
import pe.edu.pucp.redex.algorithm.SA.Ruta;
import pe.edu.pucp.redex.algorithm.SA.SimulatedAnnealing;
import pe.edu.pucp.redex.model.*;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.utils.LectorArchivos;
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

		List<Ruta> rutasUsadas = new ArrayList<>();
		List<Prueba> escalas = new ArrayList<>();
		//Vuelo 1
		Prueba pr1 =  new Prueba();
		pr1.setOrigen("SABE");
		pr1.setDestino("RKSI");
		escalas.add(pr1);

		//Vuelo 2
		Prueba pr2 =  new Prueba();
		pr2.setOrigen("SPIM");
		pr2.setDestino("SVMI");
		escalas.add(pr2);

		//Vuelo 3
		Prueba pr3 =  new Prueba();
		pr3.setOrigen("SABE");
		pr3.setDestino("RKSI");
		escalas.add(pr3);

		//Vuelo 4
		Prueba pr4 =  new Prueba();
		pr4.setOrigen("OMDB");
		pr4.setDestino("WMKK");
		escalas.add(pr4);

		//Prueba del algoritmo Simulated Annealing
		SimulatedAnnealing sa = new SimulatedAnnealing(100, 0.01, 0.90, 5);

		int i=0;
		for (Prueba prs: escalas){
			for (Aeropuerto aeropuerto : aeropuertos) {
				if (origen == null && aeropuerto.getCodigo().equals(prs.getOrigen())) {
					origen = aeropuerto;
				}
				else if (destino == null && aeropuerto.getCodigo().equals(prs.getDestino())) {
					destino = aeropuerto;
				}
				if(origen!= null && destino !=null)break; //Encontró ambos valores
			}
			Ruta mejorRuta = sa.encontrarRuta(origen, destino, 24); // Hora máxima de llegada en horas militares
			// Imprimir la mejor ruta encontrada
			System.out.println("Vuelo #" + (i+1));
			for(Vuelo vuelo:mejorRuta.getVuelos()){
				System.out.print(vuelo.getAeropuertoOrigen().getNombre() +
								"(" + "GMT"+ vuelo.getAeropuertoOrigen().getHorario() + " " +
								vuelo.getHoraSalidaOrigen().getDayOfMonth()+ "/" + vuelo.getHoraSalidaOrigen().getDayOfMonth() + "/" + vuelo.getHoraSalidaOrigen().getDayOfMonth() + " - " +
						vuelo.getHoraSalidaOrigen().getHour() + ":" + vuelo.getHoraSalidaOrigen().getMinute()
								+ ")" +" -> ");

				System.out.print(vuelo.getAeropuertoDestino().getNombre() +
								"(" + "GMT"+ vuelo.getAeropuertoDestino().getHorario() + " " +
								vuelo.getHoraLlegadaDestino().getDayOfMonth()+ "/" + vuelo.getHoraLlegadaDestino().getDayOfMonth() + "/" + vuelo.getHoraLlegadaDestino().getDayOfMonth() + " - " +
						vuelo.getHoraLlegadaDestino().getHour() + ":" + vuelo.getHoraLlegadaDestino().getMinute()
								+ ")\n");
			}
			i++;
			System.out.print("\n");
			origen = null;
			destino=null;
		}
	}

	public void imprimeInfoAeropuerto(Vuelo vuelo){
		System.out.print(vuelo.getAeropuertoOrigen().getNombre() +
				"(" + "GMT"+ vuelo.getAeropuertoOrigen().getHorario() + " " +
				vuelo.getHoraSalidaOrigen().getDayOfMonth()+ "/" + vuelo.getHoraSalidaOrigen().getDayOfMonth() + "/" + vuelo.getHoraSalidaOrigen().getDayOfMonth() + " - " +
				vuelo.getHoraSalidaOrigen().getHour() + ":" + vuelo.getHoraSalidaOrigen().getMinute()
				+ ")" +" -> ");

		System.out.print(vuelo.getAeropuertoDestino().getNombre() +
						"(" + "GMT"+ vuelo.getAeropuertoDestino().getHorario() + " " +
						vuelo.getHoraLlegadaDestino().getDayOfMonth()+ "/" + vuelo.getHoraLlegadaDestino().getDayOfMonth() + "/" + vuelo.getHoraLlegadaDestino().getDayOfMonth() + " - " +
				vuelo.getHoraLlegadaDestino().getHour() + ":" + vuelo.getHoraLlegadaDestino().getMinute()
						+ ")\n");
	}
}
