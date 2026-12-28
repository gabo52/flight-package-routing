package pe.edu.pucp.redex.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.PaqueteRepository;

import static org.junit.jupiter.api.Assertions.*;

class EnviosTest extends ApiTest {
    private static final String TRAYECTORIAS = "/envios/listarTrayectoriasXEnviosV2";
    private static final int MAS_DE_LO_QUE_CABE = 900;

    @Autowired
    private EnvioRepository envioRepository;
    @Autowired
    private PaqueteRepository paqueteRepository;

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
    }

    private boolean hayRechazados(String desde, String hasta) {
        ResponseEntity<String> respuesta =
                cliente.getForEntity("/envios/hayRechazados/{desde}/{hasta}", String.class, desde, hasta);
        assertEquals(OK, respuesta.getStatusCode());
        return Boolean.parseBoolean(respuesta.getBody());
    }
}
