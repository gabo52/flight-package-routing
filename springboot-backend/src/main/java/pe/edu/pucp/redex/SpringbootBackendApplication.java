package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pe.edu.pucp.redex.algorithm.SA.Prueba;
import pe.edu.pucp.redex.algorithm.SA.Ruta;
import pe.edu.pucp.redex.model.*;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.utils.LectorArchivos;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class SpringbootBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringbootBackendApplication.class, args);
	}
}
