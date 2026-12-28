package pe.edu.pucp.redex.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatusCode;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.VueloRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:sqlite:target/redex-simultaneas-test.db")
class PeticionesSimultaneasTest {
    private static final int PETICIONES = 8;
    private static final int PAQUETES = 2;
    private static final HttpStatusCode OK = HttpStatusCode.valueOf(200);

    @Autowired
    private TestRestTemplate cliente;
    @Autowired
    private AeropuertoRepository aeropuertoRepository;
    @Autowired
    private VueloRepository vueloRepository;
    @Autowired
    private EnvioRepository envioRepository;

    @Test
    void dosCargasSimultaneasNoDuplicanLosVuelos() throws Exception {
        assertTodasCorrectas(enParalelo(Collections.nCopies(2, this::cargarDatos)));
        assertEquals(30, aeropuertoRepository.count());
        assertEquals(2866 * 4, vueloRepository.count(), "Las dos cargas no deben duplicar los vuelos");
    }

    @Test
    void lasPlanificacionesSimultaneasNoFallanNiPierdenDatos() throws Exception {
        assertEquals(OK, cargarDatos());

        List<Callable<HttpStatusCode>> peticiones = new ArrayList<>();
        for (int i = 1; i <= PETICIONES; i++) {
            int numero = i;
            peticiones.add(() -> planificarEnvio(numero));
            peticiones.add(this::consultarCapacidades);
        }
        assertTodasCorrectas(enParalelo(peticiones));

        int total = PETICIONES * PAQUETES;
        Aeropuerto origen = aeropuertoRepository.findAll().stream()
                .filter(aeropuerto -> aeropuerto.getCodigo().equals("SKBO")).findFirst().orElseThrow();
        assertEquals(total, origen.getAlmacenamientoPorIntervalo().get(LocalDateTime.of(2024, 6, 17, 15, 0)));
        assertEquals(total, vueloRepository.findAll().stream()
                .mapToInt(vuelo -> vuelo.getCapacidadTotal() - vuelo.getCapacidadDisponible()).sum());
        assertEquals(PETICIONES, envioRepository.findAll().stream().map(Envio::getNumeroTracking).distinct().count());
    }

    private HttpStatusCode cargarDatos() {
        return cliente.postForEntity("/cargarDatosDesdeArchivosVuelosAeropuerto/2024-06-16/3", null, String.class)
                .getStatusCode();
    }

    private HttpStatusCode consultarCapacidades() {
        return cliente.getForEntity("/aeropuertos/capacidades/2024-06-17T15:00:00", String.class).getStatusCode();
    }

    private HttpStatusCode planificarEnvio(int numero) {
        String linea = "SKBO-%09d-20240617-10:00-SPIM:%02d".formatted(numero, PAQUETES);
        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("files", new ByteArrayResource(linea.getBytes()) {
            @Override
            public String getFilename() {
                return "envios.txt";
            }
        });
        return cliente.postForEntity("/envios/cargarVariosArchivosYProcesar?hini=2024-06-17T10:00:00",
                cuerpo, String.class).getStatusCode();
    }

    private static List<HttpStatusCode> enParalelo(List<Callable<HttpStatusCode>> peticiones) throws Exception {
        try (ExecutorService hilos = Executors.newFixedThreadPool(peticiones.size())) {
            List<HttpStatusCode> respuestas = new ArrayList<>();
            for (Future<HttpStatusCode> respuesta : hilos.invokeAll(peticiones)) {
                respuestas.add(respuesta.get());
            }
            return respuestas;
        }
    }

    private static void assertTodasCorrectas(List<HttpStatusCode> respuestas) {
        assertTrue(respuestas.stream().allMatch(OK::equals), "Respuestas: " + respuestas);
    }
}
