package pe.edu.pucp.redex.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO.Dia;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO.Ocupacion;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO.Ruta;
import pe.edu.pucp.redex.dto.Estadisticas.ResumenDTO;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.service.EstadisticasService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EstadisticasTest extends ApiTest {
    private static final LocalDate DIA_17 = LocalDate.of(2024, 6, 17);

    @Autowired
    private EstadisticasService estadisticasService;
    @Autowired
    private EnvioRepository envioRepository;

    @BeforeEach
    void empezarSinEnvios() {
        assertEquals(OK, cargarDatos());
    }

    @Test
    void cuentaLosEnviosPorEstadoYPorDia() {
        assertEquals(OK, planificarEnvio(1, 3));
        assertEquals(OK, planificarEnvio(2, 900));
        assertEquals(OK, subirArchivo("/envios/cargarVariosArchivosEnvios", "files", "SKBO-000000003-20240619-10:00-EHAM:05"));

        EstadisticasDTO datos = consultar("");

        assertEquals(3, datos.envios());
        assertEquals(908, datos.paquetes());
        assertEquals(1, datos.planificados());
        assertEquals(1, datos.pendientes());
        assertEquals(1, datos.rechazados());
        assertEquals(List.of(new Dia(DIA_17, 1, 0, 1), new Dia(DIA_17.plusDays(2), 0, 1, 0)), datos.dias());
        assertEquals(List.of(new Ruta("Bogota", "Lima", 2, 903), new Ruta("Bogota", "Amsterdam", 1, 5)), datos.rutas());
    }

    @Test
    void mideLaEntregaLosVuelosYLosAlmacenes() {
        assertEquals(OK, planificarEnvio(1, 30));
        Envio envio = envioRepository.findAll().get(0);
        long minutos = Duration.between(envio.getHoraRealSalidaOrigen(), envio.getHoraRealLlegadaDestino()).toMinutes();

        EstadisticasDTO datos = consultar("");

        assertEquals((int) minutos, datos.minutosEntrega());
        List<Ocupacion> tramos = datos.ocupacionVuelos();
        assertEquals(List.of(25, 50, 75, 100), tramos.stream().map(Ocupacion::hasta).toList());
        assertTrue(tramos.get(0).vuelos() > 0, "30 de 120 plazas es justo el 25 %");
        assertEquals(0, tramos.stream().skip(1).mapToInt(Ocupacion::vuelos).sum());
        assertTrue(datos.almacenes().stream().allMatch(almacen -> almacen.paquetes() == 30 && almacen.capacidad() == 850));
        assertEquals(LocalDateTime.parse("2024-06-17T15:00:00"), datos.almacenes().stream()
                .filter(almacen -> almacen.nombre().equals("Bogota")).findFirst().orElseThrow().hora());
    }

    @Test
    void unaFechaDisparatadaNoDisparaLaRespuesta() {
        assertEquals(OK, subirArchivo("/envios/cargarVariosArchivosEnvios", "files", """
                SKBO-000000001-20240617-10:00-SPIM:01
                SKBO-000000002-90240617-10:00-SPIM:01"""));

        assertEquals(2, consultar("").dias().size());
        assertEquals(2, estadisticasService.calcular(LocalDate.MIN, LocalDate.MAX).envios());
    }

    @Test
    void losPendientesNoCuentanEnLaEntregaMedia() {
        assertEquals(OK, planificarEnvio(1, 1));
        Integer media = consultar("").minutosEntrega();

        assertEquals(OK, subirArchivo("/envios/cargarVariosArchivosEnvios", "files", "SKBO-000000002-20240617-11:00-EHAM:05"));

        assertEquals(media, consultar("").minutosEntrega());
    }

    @Test
    void ordenaLosAlmacenesPorOcupacionYListaMasDeTresRutas() {
        assertEquals(OK, subirArchivo("/envios/cargarVariosArchivosYProcesar?hini=2024-06-17T10:00:00", "files", """
                SKBO-000000001-20240617-10:00-SEQM:01
                SKBO-000000002-20240617-10:00-SVMI:02
                SKBO-000000003-20240617-10:00-SBBR:03
                SKBO-000000004-20240617-10:00-SPIM:04
                SKBO-000000005-20240617-10:00-SLLP:05"""));

        EstadisticasDTO datos = consultar("");

        assertEquals(5, datos.rutas().size());
        assertEquals("Bogota", datos.almacenes().get(0).nombre());
        List<Integer> paquetes = datos.almacenes().stream().map(EstadisticasDTO.Almacen::paquetes).toList();
        assertEquals(paquetes.stream().sorted(Comparator.reverseOrder()).toList(), paquetes);
        assertTrue(new HashSet<>(paquetes).size() > 1);
    }

    @Test
    void losAlmacenesTambienSeFiltranPorFecha() {
        assertEquals(OK, planificarEnvio(1, 1));

        assertEquals(List.of(), consultar("?desde=2024-06-25").almacenes());
    }

    @Test
    void elPeriodoIncluyeSusDosDias() {
        assertEquals(OK, planificarEnvio(1, 3));

        assertEquals(1, consultar("?desde=2024-06-17&hasta=2024-06-17").envios());
        assertEquals(1, consultar("?desde=2024-06-17").envios());
        assertEquals(1, consultar("?hasta=2024-06-17").envios());
        EstadisticasDTO antes = consultar("?hasta=2024-06-16");
        assertEquals(0, antes.envios());
        assertNull(antes.minutosEntrega());
        assertEquals(List.of(), antes.dias());
        assertEquals(List.of(), antes.almacenes());
        assertEquals(HttpStatus.BAD_REQUEST, cliente.getForEntity("/estadisticas?desde=2024-06-18&hasta=2024-06-17",
                String.class).getStatusCode());
    }

    @Test
    void elResumenDiceQueHayEnCursoYQueVuelosHay() {
        assertEquals(OK, planificarEnvio(1, 3));
        assertEquals(OK, planificarEnvio(2, 900));
        LocalDateTime llegada = envioRepository.findAll().get(0).getHoraRealLlegadaDestino();

        assertEquals(0, resumir("2024-06-17T14:59:59").enCurso());
        assertEquals(1, resumir("2024-06-17T15:00:00").enCurso());
        assertEquals(0, estadisticasService.resumir(llegada).enCurso());

        ResumenDTO resumen = cliente.getForObject("/estadisticas/resumen", ResumenDTO.class);
        assertEquals(1, resumen.rechazados());
        assertEquals(0, resumen.pendientes());
        assertTrue(resumen.vuelos() > 0);
        assertTrue(resumen.primerVuelo().isBefore(resumen.ultimoVuelo()));
        assertEquals(List.of("Rechazado", "Planificado"),
                resumen.ultimosEnvios().stream().map(ResumenDTO.EnvioReciente::estado).toList(), "El último, primero");
    }

    private ResumenDTO resumir(String ahora) {
        return estadisticasService.resumir(LocalDateTime.parse(ahora));
    }

    private EstadisticasDTO consultar(String periodo) {
        return cliente.getForObject("/estadisticas" + periodo, EstadisticasDTO.class);
    }
}
