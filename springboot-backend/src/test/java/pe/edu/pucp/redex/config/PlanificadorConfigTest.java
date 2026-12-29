package pe.edu.pucp.redex.config;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.redex.algorithm.BusquedaExacta;
import pe.edu.pucp.redex.algorithm.aco.ACO;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class PlanificadorConfigTest {
    private static final Duration MEDIA_HORA = Duration.ofMinutes(30);

    private final PlanificadorConfig config = new PlanificadorConfig();

    @Test
    void eligeElAlgoritmoConfigurado() {
        assertInstanceOf(BusquedaExacta.class, config.planificador("exacta", MEDIA_HORA).getBuscador());
        assertInstanceOf(ACO.class, config.planificador("hormigas", MEDIA_HORA).getBuscador());
        assertThrows(IllegalArgumentException.class, () -> config.planificador("otro", MEDIA_HORA));
    }
}
