package pe.edu.pucp.redex.config;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.redex.algorithm.BusquedaExacta;
import pe.edu.pucp.redex.algorithm.aco.ACO;

import static org.junit.jupiter.api.Assertions.*;

class PlanificadorConfigTest {
    private final PlanificadorConfig config = new PlanificadorConfig();

    @Test
    void eligeElAlgoritmoConfigurado() {
        assertInstanceOf(BusquedaExacta.class, config.planificador("exacta").getBuscador());
        assertInstanceOf(ACO.class, config.planificador("hormigas").getBuscador());
        assertThrows(IllegalArgumentException.class, () -> config.planificador("otro"));
    }
}
