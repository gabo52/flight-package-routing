package pe.edu.pucp.redex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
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
