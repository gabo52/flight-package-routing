package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pe.edu.pucp.redex.algorithm.genetic2.genetic.GAPoblacion;


@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);


		GAPoblacion poblacion = new GAPoblacion(100,5);
		poblacion.imprimirRutas();
	}
}
