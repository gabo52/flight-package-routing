package pe.edu.pucp.redex.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.VueloRepository;

import java.net.Socket;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class PeticionesSimultaneasTest extends ApiTest {
    private static final int PETICIONES = 8;
    private static final int PAQUETES = 2;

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
            peticiones.add(() -> planificarEnvio(numero, PAQUETES));
            peticiones.add(this::consultarCapacidades);
        }
        assertTodasCorrectas(enParalelo(peticiones));

        int total = PETICIONES * PAQUETES;
        Aeropuerto origen = aeropuertoRepository.findAll().stream()
                .filter(aeropuerto -> aeropuerto.getCodigo().equals("SKBO")).findFirst().orElseThrow();
        assertEquals(total, origen.getAlmacenamientoPorIntervalo().get(LocalDateTime.of(2024, 6, 17, 15, 0)));
        int plazas = 0;
        for (JsonNode envio : cliente.getForObject("/envios", JsonNode.class)) {
            plazas += PAQUETES * envio.get("vuelos").size();
        }
        assertEquals(plazas, vueloRepository.findAll().stream()
                .mapToInt(vuelo -> vuelo.getCapacidadTotal() - vuelo.getCapacidadDisponible()).sum());
        assertEquals(PETICIONES, envioRepository.findAll().stream().map(Envio::getNumeroTracking).distinct().count());
    }

    @Test
    void unaSubidaLentaNoBloqueaALasDemas() throws Exception {
        try (Socket lenta = new Socket("localhost", puerto);
             ExecutorService hilos = Executors.newSingleThreadExecutor()) {
            lenta.getOutputStream().write(("POST /api/envios/cargarEnviosTxt HTTP/1.1\r\nHost: localhost\r\n"
                    + "Content-Type: multipart/form-data; boundary=x\r\nContent-Length: 5000\r\n\r\n--x\r\n").getBytes());
            lenta.getOutputStream().flush();
            Thread.sleep(500);

            Future<HttpStatusCode> otra = hilos.submit(this::cargarDatos);
            try {
                assertEquals(OK, otra.get(10, TimeUnit.SECONDS));
            } finally {
                lenta.close();
            }
        }
    }

    private HttpStatusCode consultarCapacidades() {
        return cliente.getForEntity("/aeropuertos/capacidades/2024-06-17T15:00:00", String.class).getStatusCode();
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
