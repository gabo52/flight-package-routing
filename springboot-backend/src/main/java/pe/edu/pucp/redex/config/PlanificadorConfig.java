package pe.edu.pucp.redex.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pe.edu.pucp.redex.algorithm.BusquedaExacta;
import pe.edu.pucp.redex.algorithm.Planificador;
import pe.edu.pucp.redex.algorithm.aco.ACO;

@Configuration
public class PlanificadorConfig {
    @Bean
    public Planificador planificador(@Value("${redex.algoritmo}") String algoritmo) {
        return new Planificador(switch (algoritmo) {
            case "exacta" -> new BusquedaExacta();
            case "hormigas" -> new ACO();
            default -> throw new IllegalArgumentException(
                    "redex.algoritmo debe ser 'exacta' u 'hormigas', no '" + algoritmo + "'");
        });
    }
}
