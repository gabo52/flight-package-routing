package pe.edu.pucp.redex.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.PaqueteRepository;
import pe.edu.pucp.redex.repository.VueloRepository;

import static org.junit.jupiter.api.Assertions.*;

class EnviosTest extends ApiTest {
    private static final String TRAYECTORIAS = "/envios/listarTrayectoriasXEnviosV2";
    private static final int MAS_DE_LO_QUE_CABE = 900;

    @Autowired
    private EnvioRepository envioRepository;
    @Autowired
    private PaqueteRepository paqueteRepository;
    @Autowired
    private VueloRepository vueloRepository;
    @Autowired
    private JdbcTemplate baseDeDatos;

    @BeforeEach
    void empezarSinEnvios() {
        assertEquals(OK, cargarDatos());
    }

    @Test
    void recargarLosDatosBorraLosEnviosAnteriores() {
        assertEquals(OK, planificarEnvio(1, 2));
        assertNotEquals("[]", cliente.getForObject(TRAYECTORIAS, String.class));

        assertEquals(OK, cargarDatos());

        assertEquals(0, envioRepository.count());
        assertEquals(0, paqueteRepository.count());
        assertEquals(0, contar("envio_x_vuelo"));
        assertEquals(0, contar("paquete_x_vuelo"));
        ResponseEntity<String> trayectorias = cliente.getForEntity(TRAYECTORIAS, String.class);
        assertEquals(OK, trayectorias.getStatusCode());
        assertEquals("[]", trayectorias.getBody());
    }

    @Test
    void avisaSiHuboEnviosRechazadosEnElPeriodo() {
        assertEquals(OK, planificarEnvio(1, 2));
        assertFalse(hayRechazados("2024-06-17T00:00:00", "2024-06-18T00:00:00"));

        assertEquals(OK, planificarEnvio(2, MAS_DE_LO_QUE_CABE));

        assertTrue(hayRechazados("2024-06-17T00:00:00", "2024-06-18T00:00:00"));
        assertFalse(hayRechazados("2024-06-17T00:00:00", "2024-06-17T14:00:00"));
        assertTrue(hayRechazados("2024-06-17T15:00:00", "2024-06-17T15:00:00"), "Los límites están incluidos");
    }

    @Test
    void unaCargaFallidaConservaLosDatosAnteriores() {
        assertEquals(OK, planificarEnvio(1, 2));
        long vuelos = vueloRepository.count();

        HttpStatusCode respuesta = subirArchivo("/cargarDatosSimulacionColapso/2024-06-16/1", "file",
                "SKBO-000000001-20240617-10:00-RPLL:02");

        assertEquals(HttpStatus.BAD_REQUEST, respuesta);
        assertEquals(1, envioRepository.count());
        assertEquals(vuelos, vueloRepository.count());
    }

    @Test
    void rechazaUnNumeroDeDiasNegativo() {
        assertEquals(OK, planificarEnvio(1, 2));

        assertEquals(HttpStatus.BAD_REQUEST, cliente.postForEntity(
                "/cargarDatosDesdeArchivosVuelosAeropuerto/2024-06-16/-1", null, String.class).getStatusCode());

        assertEquals(1, envioRepository.count());
    }

    @Test
    void unEnvioDivididoApareceEnLaListaYEnElMapa() {
        assertEquals(OK, planificarEnvio(1, 130));

        assertEquals(1, consultar("/envios/listarHastaFecha/2024-06-17T16:00:00").size());
        assertEquals(2, consultar(TRAYECTORIAS).size());
        JsonNode envio = consultar("/envios").get(0);
        assertTrue(envio.get("horaRealLlegadaDestino").asText().startsWith("2024-06-1"));
    }

    @Test
    void desactivarUnAeropuertoNoDescolocaALosDemas() {
        try {
            cliente.delete("/aeropuertos/3");

            assertEquals(OK, planificarEnvio(1, 2));
            for (JsonNode aeropuerto : consultar("/aeropuertos")) {
                boolean usado = aeropuerto.get("codigo").asText().matches("SKBO|SPIM");
                assertEquals(usado, !aeropuerto.get("almacenamientoPorIntervalo").isEmpty(), aeropuerto.get("codigo").asText());
            }
            assertEquals(OK, cargarDatos());
        } finally {
            baseDeDatos.update("UPDATE aeropuerto SET activo = 1");
        }
    }

    private JsonNode consultar(String url) {
        return cliente.getForObject(url, JsonNode.class);
    }

    private int contar(String tabla) {
        return baseDeDatos.queryForObject("SELECT COUNT(*) FROM " + tabla, Integer.class);
    }

    private boolean hayRechazados(String desde, String hasta) {
        ResponseEntity<String> respuesta =
                cliente.getForEntity("/envios/hayRechazados/{desde}/{hasta}", String.class, desde, hasta);
        assertEquals(OK, respuesta.getStatusCode());
        return Boolean.parseBoolean(respuesta.getBody());
    }
}
