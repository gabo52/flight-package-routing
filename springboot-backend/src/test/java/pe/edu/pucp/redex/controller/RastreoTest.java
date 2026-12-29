package pe.edu.pucp.redex.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import pe.edu.pucp.redex.dto.Envios.RastreoDTO;
import pe.edu.pucp.redex.dto.Envios.RastreoDTO.Ruta;
import pe.edu.pucp.redex.dto.Envios.RastreoDTO.Tramo;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.MotivoRechazo;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.service.RastreoService;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RastreoTest extends ApiTest {
    private static final LocalDateTime SALIDA = LocalDateTime.parse("2024-06-17T15:00:00");

    @Autowired
    private RastreoService rastreoService;
    @Autowired
    private EnvioRepository envioRepository;

    @BeforeEach
    void empezarSinEnvios() {
        assertEquals(OK, cargarDatos());
    }

    @Test
    void encuentraUnEnvioPorSuNumero() {
        assertEquals(OK, planificarEnvio(1, 2));
        String numero = numeroDelEnvio();

        RastreoDTO rastreo = cliente.getForObject("/envios/rastreo?numero={numero}", RastreoDTO.class, numero);

        assertEquals(numero, rastreo.numeroTracking());
        assertEquals("En destino", rastreo.estado(), "El envío es de 2024");
        assertEquals("SKBO", rastreo.origen().codigo());
        assertEquals("SPIM", rastreo.destino().codigo());
        assertEquals(2, rastreo.numeroPaquetes());
        assertEquals(SALIDA, rastreo.salida());
    }

    @Test
    void unNumeroQueNoExisteDa404() {
        assertEquals(OK, planificarEnvio(1, 2));
        String numero = numeroDelEnvio();

        assertEquals(HttpStatus.NOT_FOUND, buscar("NoExiste").getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, buscar(" ").getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND, buscar("a/b").getStatusCode());
        assertEquals(OK, buscar(" " + numero + " ").getStatusCode(), "Los espacios al copiar no importan");
    }

    @Test
    void diceDondeEstaEnCadaMomento() {
        assertEquals(OK, planificarEnvio(1, 2));
        List<Tramo> vuelos = rastrear(SALIDA).rutas().get(0).vuelos();
        Tramo primero = vuelos.get(0);
        Tramo ultimo = vuelos.get(vuelos.size() - 1);
        assertTrue(vuelos.size() > 1, "La ruta de prueba hace escala");

        comprobar(primero.salida().minusSeconds(1), "En origen", "En Bogota, esperando su vuelo");
        for (int i = 0; i < vuelos.size(); i++) {
            Tramo vuelo = vuelos.get(i);
            comprobar(vuelo.salida(), "En camino",
                    "Volando de " + vuelo.origen().nombre() + " a " + vuelo.destino().nombre());
            if (i > 0) {
                comprobar(vuelo.salida().minusSeconds(1), "En camino", "En escala en " + vuelo.origen().nombre());
            }
        }
        comprobar(ultimo.llegada(), "En destino", "Llegó a Lima");
        assertEquals(ultimo.llegada(), rastrear(SALIDA).llegada());
    }

    @Test
    void unEnvioDivididoMuestraTodasSusRutas() {
        assertEquals(OK, planificarEnvio(1, 130));

        List<Ruta> rutas = rastrear(SALIDA).rutas();

        assertTrue(rutas.size() > 1);
        assertEquals(130, rutas.stream().mapToInt(Ruta::paquetes).sum());
        assertEquals(rutas.size(), new HashSet<>(rutas.stream().map(Ruta::vuelos).toList()).size());
    }

    @Test
    void unEnvioInactivoNoSeEncuentra() {
        assertEquals(OK, planificarEnvio(1, 1));
        Envio envio = envioRepository.findAll().get(0);
        envio.setActivo(false);
        envioRepository.save(envio);

        assertTrue(rastreoService.buscar(envio.getNumeroTracking(), SALIDA).isEmpty());
    }

    @Test
    void unEnvioRechazadoOPendienteNoTieneRuta() {
        assertEquals(OK, planificarEnvio(1, 900));
        assertSinRuta("Rechazado");
        assertEquals(MotivoRechazo.SIN_ESPACIO, rastrear(SALIDA).motivoRechazo());

        assertEquals(OK, cargarDatos());
        assertEquals(OK, subirArchivo("/envios/cargarVariosArchivosEnvios", "files", "SKBO-000000001-20240617-10:00-SPIM:02"));
        assertSinRuta("Pendiente");
    }

    private void assertSinRuta(String estado) {
        RastreoDTO rastreo = rastrear(SALIDA);
        assertEquals(estado, rastreo.estado());
        assertNull(rastreo.llegada());
        assertEquals(List.of(), rastreo.rutas());
    }

    private void comprobar(LocalDateTime momento, String estado, String ubicacion) {
        RastreoDTO rastreo = rastrear(momento);
        assertEquals(estado, rastreo.estado());
        assertEquals(List.of(ubicacion), rastreo.rutas().stream().map(Ruta::ubicacion).toList());
    }

    private RastreoDTO rastrear(LocalDateTime momento) {
        return rastreoService.buscar(numeroDelEnvio(), momento).orElseThrow();
    }

    private String numeroDelEnvio() {
        return envioRepository.findAll().get(0).getNumeroTracking();
    }

    private ResponseEntity<String> buscar(String numero) {
        return cliente.getForEntity("/envios/rastreo?numero={numero}", String.class, numero);
    }
}
