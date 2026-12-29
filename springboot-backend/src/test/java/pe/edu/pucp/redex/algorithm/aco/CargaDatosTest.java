package pe.edu.pucp.redex.algorithm.aco;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.VueloRepository;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:sqlite:target/redex-test.db", "spring.jpa.hibernate.ddl-auto=create-drop"})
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

        Aeropuerto ocupado = aeropuertos.get(0);
        LocalDateTime hora = LocalDateTime.of(2024, 6, 16, 10, 0);
        ocupado.registrarAlmacenamiento(hora, hora.plusHours(1), 5);
        aeropuertoRepository.save(ocupado);

        // Una segunda carga reutiliza los aeropuertos existentes, pero con los almacenes vacíos
        sistemaVuelos.cargarDatosBD(AEROPUERTOS, VUELOS, LocalDate.of(2024, 6, 17), 0);
        assertEquals(SistemaVuelos.NUM_AEROPUERTOS, aeropuertoRepository.count());
        assertTrue(aeropuertoRepository.findById(ocupado.getIdAeropuerto()).orElseThrow()
                .getAlmacenamientoPorIntervalo().isEmpty());
    }

    @Test
    void dosCargasSimultaneasNoFallan() throws Exception {
        ArrayList<Aeropuerto> aeropuertos = LectorArchivos.LeerAeropuertos(AEROPUERTOS);
        try (ExecutorService hilos = Executors.newFixedThreadPool(2)) {
            for (int intento = 0; intento < 5; intento++) {
                SistemaVuelos compartido = new SistemaVuelos();
                Runnable carga = () -> compartido.cargarVuelosDesdeArchivo(
                        VUELOS, aeropuertos, LocalDate.of(2024, 6, 16), 6, false);
                Future<?> primera = hilos.submit(carga);
                Future<?> segunda = hilos.submit(carga);
                primera.get();
                segunda.get();
            }
        }
    }
}
