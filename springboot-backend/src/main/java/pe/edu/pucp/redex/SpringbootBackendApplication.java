package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import pe.edu.pucp.redex.algorithm.aco.ACO;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.utils.LectorArchivos;
import java.util.ArrayList;

@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);
//		String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt";
//		String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v3.txt";
//		String pathEnvios = "src/main/java/pe/edu/pucp/redex/data/consolidado03012024.txt";
//
//
//
//		SistemaVuelos sistemaVuelos = new SistemaVuelos();
//		sistemaVuelos.cargarDatos(pathAeropuertos, pathVuelos,3); // Se guardan los vuelos y los aeropuertos en el sistema de vuelos
//		ArrayList<Envio> envios = LectorArchivos.LeerEnvios(pathEnvios,sistemaVuelos.getAeropuertos());
//
//		ACO.procesarEnvios(sistemaVuelos,envios);
	}

	@Bean
	public WebMvcConfigurer corsConfigurer(){
		return new WebMvcConfigurer() {
			@Override
			public void addCorsMappings(CorsRegistry registry){
				registry
						.addMapping("/**")
						.allowedOrigins("http://localhost:5173")
						.allowedMethods("*")
						.allowedHeaders("*");
				System.out.println("CORS configuration applied");

			}
		};
	}

}
