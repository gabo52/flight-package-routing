package pe.edu.pucp.redex.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.PaqueteRepository;
import pe.edu.pucp.redex.repository.VueloRepository;
import pe.edu.pucp.redex.service.CargaDatosService;
import pe.edu.pucp.redex.service.EnvioService;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    @Autowired
    private CargaDatosService cargaDatosService;
    @Autowired
    private EnvioService envioService;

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
        assertNull(motivoRechazo("2024-06-17T00:00:00", "2024-06-18T00:00:00"));

        assertEquals(OK, planificarEnvio(2, MAS_DE_LO_QUE_CABE));

        assertEquals("SIN_ESPACIO", motivoRechazo("2024-06-17T00:00:00", "2024-06-18T00:00:00"));
        assertNull(motivoRechazo("2024-06-17T00:00:00", "2024-06-17T14:00:00"));
        assertEquals("SIN_ESPACIO", motivoRechazo("2024-06-17T15:00:00", "2024-06-17T15:00:00"), "Los límites están incluidos");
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
    void cargaVuelosYEnviosALaVez() {
        assertEquals(OK, subirArchivo("/cargarDatosSimulacionColapso/2024-06-16/1", "file", """
                SKBO-000000001-20240617-10:00-SPIM:02
                SKBO-000000002-20240617-10:00-SPIM:02"""));

        assertEquals(2, envioRepository.count());
    }

    @Test
    void unaRecargaInterrumpidaConservaLosEnvios() {
        assertEquals(OK, planificarEnvio(1, 1));
        InputStream cortado = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("corte");
            }
        };

        assertThrows(RuntimeException.class, () -> cargaDatosService.recargar(null, 0));
        assertEquals(1, envioRepository.count());
        assertThrows(IOException.class, () -> cargaDatosService.recargarConEnvios(LocalDate.of(2024, 6, 16), 0, cortado));
        assertEquals(1, envioRepository.count());
    }

    @Test
    void siFallaUnEnvioNoSeGuardaNingunoDelLote() {
        List<Envio> lote = new ArrayList<>();
        for (Paquete paquete : Arrays.asList(new Paquete(), null)) {
            Envio envio = new Envio();
            envio.setPaquetes(new ArrayList<>(Arrays.asList(paquete)));
            lote.add(envio);
        }

        assertThrows(RuntimeException.class, () -> envioService.procesarEnvios(lote));

        assertEquals(0, envioRepository.count());
    }

    @Test
    void unRechazoAntiguoSinMotivoCuentaComoFaltaDeEspacio() {
        assertEquals(OK, planificarEnvio(1, MAS_DE_LO_QUE_CABE));
        baseDeDatos.update("UPDATE envio SET motivo_rechazo = NULL");

        assertEquals("SIN_ESPACIO", motivoRechazo("2024-06-17T00:00:00", "2024-06-18T00:00:00"));
    }

    @Test
    void elMapaPuedePedirSoloLosVuelosDeUnPeriodo() {
        assertEquals(OK, planificarEnvio(1, 2));
        JsonNode vuelo = consultar(TRAYECTORIAS).get(0);
        LocalDateTime salida = LocalDateTime.parse(vuelo.get("inicio").asText());
        LocalDateTime llegada = LocalDateTime.parse(vuelo.get("fin").asText());

        assertEquals(1, vuelosEntre(salida.plusMinutes(1), salida.plusMinutes(2)));
        assertEquals(1, vuelosEntre(salida.minusMinutes(5), salida));
        assertEquals(0, vuelosEntre(salida.minusMinutes(5), salida.minusMinutes(1)));
        assertEquals(1, vuelosEntre(llegada, llegada.plusMinutes(1)));
        assertEquals(0, vuelosEntre(llegada.plusMinutes(1), llegada.plusMinutes(2)));
    }

    @Test
    void cuentaLosEnviosEntregados() {
        assertEquals(OK, planificarEnvio(1, 2));
        assertEquals(OK, planificarEnvio(2, MAS_DE_LO_QUE_CABE));
        LocalDateTime llegada = envioRepository.findAll().get(0).getHoraRealLlegadaDestino();

        assertEquals(1, entregados("2024-06-17T00:00:00", llegada));
        assertEquals(0, entregados("2024-06-17T00:00:00", llegada.minusSeconds(1)));
        assertEquals(0, entregados("2024-06-17T15:00:01", llegada));
    }

    @Test
    void laHoraDeRegistroEstaEnGmtSeaCualSeaElOrigen() {
        assertEquals(OK, registrar(envio(1, 5, 1)));

        assertEquals("2024-06-17T15:00:00", consultar("/envios/lista").get("envios").get(0).get("horaCreacion").asText());
    }

    @Test
    void rechazaUnNumeroDeDiasNegativo() {
        assertEquals(OK, planificarEnvio(1, 2));

        assertEquals(HttpStatus.BAD_REQUEST, cliente.postForEntity(
                "/cargarDatosDesdeArchivosVuelosAeropuerto/2024-06-16/-1", null, String.class).getStatusCode());

        assertEquals(1, envioRepository.count());
    }

    @Test
    void losPaquetesImportadosConservanSuEnvioYSusVuelos() {
        assertEquals(OK, planificarEnvio(1, 3));

        int idEnvio = envioRepository.findAll().get(0).getIdEnvio();
        assertEquals(3, paqueteRepository.count());
        var paquetes = paqueteRepository.listarConVuelos(idEnvio);
        assertEquals(List.of(1, 2, 3), paquetes.stream().map(paquete -> paquete.getNumPaquete()).toList());
        for (var paquete : paquetes) {
            assertEquals("Planificado", paquete.getEstado());
            assertFalse(paquete.getVuelos().isEmpty());
        }
    }

    @Test
    void unArchivoConUnEnvioImposibleNoGuardaNada() {
        for (String linea : List.of("SKBO-000000002-20240617-10:00-SKBO:01", "SKBO-000000002-20240617-10:00-SPIM:00")) {
            for (String url : List.of("cargarVariosArchivosEnvios", "cargarVariosArchivosYProcesar?hini=2024-06-17T10:00:00")) {
                assertNotEquals(OK, subirArchivo("/envios/" + url, "files",
                        "SKBO-000000001-20240617-10:00-SPIM:01\n" + linea), linea);
            }
        }
        assertEquals(0, envioRepository.count());
    }

    @Test
    void siFallaUnoDeLosArchivosNoSeGuardaNinguno() {
        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("files", archivo("SKBO-000000001-20240617-10:00-SPIM:01"));
        cuerpo.add("files", archivo("SKBO-000000002-20240617-10:00-XXXX:01"));

        assertNotEquals(OK, cliente.postForEntity("/envios/cargarVariosArchivosEnvios", cuerpo, String.class).getStatusCode());

        assertEquals(0, envioRepository.count());
    }

    @Test
    void noRegistraEnviosImposibles() {
        for (String datos : List.of(envio(1, 5, 0), envio(1, 5, -5), envio(5, 5, 1), "{\"numeroPaquetes\":1}")) {
            assertEquals(HttpStatus.BAD_REQUEST, registrar(datos), datos);
        }
        assertEquals(0, envioRepository.count());
        assertEquals(OK, registrar(envio(1, 5, 1)));
    }

    @Test
    void laListaVaPorPaginasYSePuedeOrdenar() {
        assertEquals(OK, subirArchivo("/envios/cargarVariosArchivosEnvios", "files", """
                SKBO-000000001-20240617-10:00-SPIM:01
                SEQM-000000002-20240617-10:00-EHAM:01
                SVMI-000000003-20240617-10:00-SPIM:01"""));

        JsonNode pagina = consultar("/envios/lista?page=1&size=2");
        assertEquals(3, pagina.get("total").asInt());
        assertEquals(1, pagina.get("envios").size());
        assertEquals("Caracas", pagina.get("envios").get(0).get("ciudadOrigen").asText());

        pagina = consultar("/envios/lista?orden=ciudadOrigen&sentido=desc");
        assertEquals(List.of("Quito", "Caracas", "Bogota"), pagina.get("envios").findValuesAsText("ciudadOrigen"));
        assertEquals("Europa", pagina.get("envios").get(0).get("continenteDestino").asText());
        assertEquals("Pendiente", pagina.get("envios").get(0).get("estado").asText());

        for (String mala : List.of("orden=contrasena", "size=0", "size=1000", "page=-1", "sentido=otro")) {
            assertEquals(HttpStatus.BAD_REQUEST, cliente.getForEntity("/envios/lista?" + mala, String.class).getStatusCode(), mala);
        }
    }

    @Test
    void lasBusquedasDeUnEnvioUsanIndices() {
        for (String consulta : List.of("SELECT * FROM envio WHERE numero_tracking = 'x'", "SELECT * FROM paquete WHERE id_envio = 1",
                "SELECT * FROM envio_x_vuelo WHERE id_envio = 1", "SELECT * FROM paquete_x_vuelo WHERE id_paquete = 1")) {
            String plan = baseDeDatos.queryForList("EXPLAIN QUERY PLAN " + consulta).toString();
            assertTrue(plan.contains("USING INDEX") || plan.contains("USING COVERING INDEX"), plan);
        }
    }

    @Test
    void unEnvioDivididoApareceEnLaListaYEnElMapa() {
        assertEquals(OK, planificarEnvio(1, 130));

        assertEquals(1, consultar("/envios/listarHastaFecha/2024-06-17T16:00:00").size());
        JsonNode envio = consultar("/envios").get(0);
        assertTrue(envio.get("vuelos").size() >= 2);
        assertEquals(envio.get("vuelos").size(), consultar(TRAYECTORIAS).size());
        assertTrue(envio.get("horaRealLlegadaDestino").asText().startsWith("2024-06-1"));
    }

    @Test
    void desactivarUnAeropuertoNoDescolocaALosDemas() {
        try {
            cliente.delete("/aeropuertos/3");

            assertEquals(OK, planificarEnvio(1, 2));
            Set<Integer> enLaRuta = new HashSet<>();
            consultar("/envios").get(0).get("vuelos").forEach(vuelo -> {
                enLaRuta.add(vuelo.get("origen").asInt());
                enLaRuta.add(vuelo.get("destino").asInt());
            });
            assertFalse(enLaRuta.contains(3));
            for (JsonNode aeropuerto : consultar("/aeropuertos")) {
                boolean usado = enLaRuta.contains(aeropuerto.get("idAeropuerto").asInt());
                assertEquals(usado, !aeropuerto.get("almacenamientoPorIntervalo").isEmpty(), aeropuerto.get("codigo").asText());
            }
            assertEquals(OK, cargarDatos());
        } finally {
            baseDeDatos.update("UPDATE aeropuerto SET activo = 1");
        }
    }

    @Test
    void cadaEnvioTieneSuPropioNumeroDeRastreo() {
        String url = "/envios/cargarVariosArchivosYProcesar?hini=2024-06-17T10:00:00";
        assertEquals(OK, subirArchivo(url, "files", """
                SKBO-000000001-20240617-10:00-SPIM:02
                SKBO-000000002-20240617-10:00-SPIM:01
                SKBO-000000003-20240617-10:00-SPIM:01"""));
        assertEquals(OK, planificarEnvio(4, 1));
        assertEquals(OK, subirArchivo("/envios/cargarEnviosTxt", "file", "SKBO-000000005-20240617-11:00-SPIM:01"));
        JsonNode pendiente = consultar("/envios").get(4);
        assertEquals(OK, cliente.postForEntity(
                "/envios/procesarDesdeHoraV2?horaIni=2024-06-17T00:00:00&horaFin=2024-06-18T00:00:00", null, String.class)
                .getStatusCode());

        Set<String> rastreos = new HashSet<>();
        for (JsonNode envio : consultar("/envios")) {
            String rastreo = envio.get("numeroTracking").asText();
            assertTrue(rastreos.add(rastreo), "Rastreo repetido: " + rastreo);
            for (JsonNode paquete : envio.get("paquetes")) {
                assertEquals(rastreo, paquete.get("numeroTracking").asText());
            }
        }
        assertEquals(5, rastreos.size());
        assertTrue(rastreos.contains(pendiente.get("numeroTracking").asText()), "Planificar no debe cambiar el rastreo");
    }

    @Test
    void devuelveElDetalleDeUnEnvioYLaListaDeVuelos() {
        assertEquals(OK, planificarEnvio(1, 2));
        JsonNode envio = consultar("/envios").get(0);
        int id = envio.get("idEnvio").asInt();

        JsonNode detalle = consultar("/envios/listarDetalleEnvioDTO/" + id);
        assertEquals(envio.get("vuelos").size(), detalle.size());
        assertEquals("Lima", detalle.get(detalle.size() - 1).get("ciudadDestino").asText());

        JsonNode vuelos = consultar("/vuelos/listarVuelosDTO");
        assertEquals(vueloRepository.count(), vuelos.size());
        assertFalse(vuelos.get(0).get("fin").isNull());
    }

    @Test
    void laOcupacionEsLaDeLaHoraConsultada() {
        assertEquals(OK, planificarEnvio(1, 3));
        baseDeDatos.update("DELETE FROM aeropuerto_capacidades");
        baseDeDatos.update("INSERT INTO aeropuerto_capacidades (id_aeropuerto, hora, capacidad_usada) VALUES (1, ?, 3), (1, ?, 7)",
                Timestamp.valueOf("2024-06-17 15:00:00"), Timestamp.valueOf("2024-06-17 16:00:00"));

        for (String consulta : List.of("capacidades", "capacidadesV2", "capacidadesPag")) {
            for (String hora : List.of("15:00:00", "15:40:00")) {
                JsonNode aeropuertos = consultar("/aeropuertos/" + consulta + "/2024-06-17T" + hora
                        + (consulta.endsWith("Pag") ? "?page=0&size=30" : ""));
                assertEquals(30, aeropuertos.size(), consulta + " " + hora);
                assertEquals(3, aeropuertos.get(0).get("capacidadUsada").asInt(), consulta + " " + hora);
            }
        }
    }

    @Test
    void planificarSinEnviosPendientesNoEsUnError() {
        assertEquals(OK, cliente.postForEntity(
                "/envios/procesarDesdeHoraV2?horaIni=2024-06-17T00:00:00&horaFin=2024-06-18T00:00:00", null, String.class)
                .getStatusCode());
    }

    @Test
    void simularColapsoSeDetieneConElPrimerRechazo() {
        assertEquals(OK, subirArchivo("/envios/cargarEnviosTxt", "file", """
                SKBO-000000001-20240617-10:00-SPIM:02
                SKBO-000000002-20240617-11:00-SPIM:900
                SKBO-000000003-20240617-11:30-SPIM:01
                SKBO-000000004-20240617-13:00-SPIM:01"""));

        assertEquals("Simulacion caida el: 2024-06-17T16:00. Envios planificados: 1", simularColapso());

        List<String> estados = new ArrayList<>();
        consultar("/envios").forEach(envio -> estados.add(envio.get("estado").asText()));
        assertEquals(List.of("Planificado", "Rechazado", "Pendiente", "Pendiente"), estados);
        assertEquals("Simulacion terminada sin colapso. Envios planificados: 2", simularColapso(), "Continúa con el resto");
    }

    @Test
    void quedarseSinVuelosNoEsUnColapso() {
        assertEquals(OK, subirArchivo("/envios/cargarEnviosTxt", "file", """
                SKBO-000000001-20240617-10:00-SPIM:02
                SKBO-000000002-20240901-10:00-SPIM:01"""));

        assertEquals("Simulacion detenida, sin colapso: no hay vuelos cargados que lleguen a tiempo para el envio del "
                + "2024-09-01T15:00. Envios planificados: 1", simularColapso());
        assertEquals("SIN_VUELOS", motivoRechazo("2024-06-01T00:00:00", "2024-12-01T00:00:00"));

        assertEquals(OK, planificarEnvio(3, MAS_DE_LO_QUE_CABE));
        assertEquals("SIN_ESPACIO", motivoRechazo("2024-06-01T00:00:00", "2024-12-01T00:00:00"), "Si hay de los dos, manda el colapso");
        JsonNode estadisticas = consultar("/estadisticas");
        assertEquals(2, estadisticas.get("rechazados").asInt());
        assertEquals(1, estadisticas.get("rechazadosSinVuelos").asInt());
    }

    @Test
    void simularColapsoTerminaSiNoHayEnviosPendientes() {
        assertEquals("Simulacion terminada sin colapso. Envios planificados: 0", simularColapso());
    }

    @Test
    void unArchivoPuedeTenerEnviosDeVariosDias() {
        assertEquals(OK, cliente.postForEntity("/cargarDatosDesdeArchivosVuelosAeropuerto/2024-06-16/12", null, String.class)
                .getStatusCode());

        assertEquals(OK, subirArchivo("/envios/cargarVariosArchivosYProcesar?hini=2024-06-17T10:00:00", "files", """
                SKBO-000000001-20240623-10:00-SPIM:01
                SKBO-000000002-20240617-10:00-SPIM:01"""));

        for (JsonNode envio : consultar("/envios")) {
            assertEquals("Planificado", envio.get("estado").asText(), envio.get("codigo").asText());
        }
    }

    private String simularColapso() {
        return assertTimeoutPreemptively(Duration.ofSeconds(20),
                () -> cliente.postForObject("/pruebas/simularColapso", null, String.class));
    }

    private JsonNode consultar(String url) {
        return cliente.getForObject(url, JsonNode.class);
    }

    private int vuelosEntre(LocalDateTime desde, LocalDateTime hasta) {
        return consultar(TRAYECTORIAS + "?desde=" + desde + "&hasta=" + hasta).size();
    }

    private int entregados(String desde, LocalDateTime hasta) {
        return cliente.getForObject("/envios/entregados/" + desde + "/" + hasta, Integer.class);
    }

    private int contar(String tabla) {
        return baseDeDatos.queryForObject("SELECT COUNT(*) FROM " + tabla, Integer.class);
    }

    private static String envio(int origen, int destino, int paquetes) {
        return """
                {"numeroPaquetes": %d, "aeropuertoOrigen": {"idAeropuerto": %d}, "aeropuertoDestino": {"idAeropuerto": %d},
                 "horaCreacion": "2024-06-17T10:00:00", "horaRealSalidaOrigen": "2024-06-17T10:00:00"}"""
                .formatted(paquetes, origen, destino);
    }

    private HttpStatusCode registrar(String datos) {
        return cliente.exchange(RequestEntity.post("/envios/procesarxPaquetes")
                .contentType(MediaType.APPLICATION_JSON).body(datos), String.class).getStatusCode();
    }

    private String motivoRechazo(String desde, String hasta) {
        ResponseEntity<String> respuesta =
                cliente.getForEntity("/envios/motivoRechazo/{desde}/{hasta}", String.class, desde, hasta);
        assertTrue(respuesta.getStatusCode().is2xxSuccessful());
        return respuesta.getBody() == null ? null : respuesta.getBody().replace("\"", "");
    }
}
