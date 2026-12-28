package pe.edu.pucp.redex.algorithm.aco;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.VueloRepository;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:target/redex-test.db")
class CargaDatosTest {
    private static final String AEROPUERTOS = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt";
    private static final String VUELOS = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v4.txt";

    @Autowired
    private SistemaVuelos sistemaVuelos;
    @Autowired
    private AeropuertoRepository aeropuertoRepository;
    @Autowired
    private VueloRepository vueloRepository;

    @Test
    void cargaAeropuertosYVuelosEnLaBaseDeDatos() {
        sistemaVuelos.cargarDatosBD(AEROPUERTOS, VUELOS, LocalDate.of(2024, 6, 16), 0);

        List<Aeropuerto> aeropuertos = aeropuertoRepository.findAll();
        assertEquals(SistemaVuelos.NUM_AEROPUERTOS, aeropuertos.size());
        for (Aeropuerto aeropuerto : aeropuertos) {
            // El planificador usa el id del aeropuerto como posición, así que ambos deben coincidir
            assertEquals(sistemaVuelos.getIndex(aeropuerto.getCodigo()) + 1, aeropuerto.getIdAeropuerto());
        }
        assertTrue(vueloRepository.count() > 0);

        // Una segunda carga reutiliza los aeropuertos existentes
        sistemaVuelos.cargarDatosBD(AEROPUERTOS, VUELOS, LocalDate.of(2024, 6, 17), 0);
        assertEquals(SistemaVuelos.NUM_AEROPUERTOS, aeropuertoRepository.count());
    }
}
