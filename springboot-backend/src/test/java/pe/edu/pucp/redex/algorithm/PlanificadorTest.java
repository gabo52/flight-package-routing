package pe.edu.pucp.redex.algorithm;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.MotivoRechazo;
import pe.edu.pucp.redex.model.Paquete;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Reglas que debe cumplir la planificación con cualquiera de los algoritmos. */
abstract class PlanificadorTest {
    protected static final int ORIGEN = 1;
    protected static final int ESCALA = 2;
    protected static final int DESTINO = 3;
    protected static final LocalDateTime DESPACHO = LocalDateTime.of(2024, 1, 3, 8, 0);
    protected static final LocalDateTime LIMITE = DESPACHO.plusDays(1);

    protected final Planificador planificador;

    protected PlanificadorTest(BuscadorRutas buscador) {
        planificador = new Planificador(buscador);
    }

    @Test
    void cadaPaqueteDescuentaCapacidadDelVuelo() {
        Vuelo primero = vuelo(ORIGEN, DESTINO, 9, 11, 2);
        Vuelo segundo = vuelo(ORIGEN, DESTINO, 12, 14, 2);
        SistemaVuelos sistema = sistemaCon(primero, segundo);

        for (int i = 0; i < 4; i++) {
            assertNotNull(buscarRuta(sistema), "El paquete " + (i + 1) + " debe tener ruta");
        }

        assertEquals(0, primero.getCapacidadDisponible());
        assertEquals(0, segundo.getCapacidadDisponible());
        assertNull(buscarRuta(sistema), "Sin capacidad disponible no debe haber ruta");
    }

    @Test
    void noReutilizaRutasDeOtroSistemaDeVuelos() {
        assertNotNull(buscarRuta(sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 5))));

        assertNull(buscarRuta(sistemaCon()), "Un sistema sin vuelos no debe devolver una ruta anterior");
    }

    @Test
    void elVueloDirectoDesdeUnaEscalaSaleDespuesDeLlegarAElla() {
        Vuelo haciaEscala = vuelo(ORIGEN, ESCALA, 9, 11, 5);
        Vuelo yaPartio = vuelo(ESCALA, DESTINO, 10, 12, 5);
        Vuelo alcanzable = vuelo(ESCALA, DESTINO, 13, 15, 5);

        List<Vuelo> ruta = buscarRuta(sistemaCon(haciaEscala, yaPartio, alcanzable));

        assertEquals(List.of(haciaEscala, alcanzable), ruta);
    }

    @Test
    void sinConexionAlcanzableNoHayRuta() {
        Vuelo haciaEscala = vuelo(ORIGEN, ESCALA, 9, 11, 5);
        Vuelo yaPartio = vuelo(ESCALA, DESTINO, 10, 12, 5);

        assertNull(buscarRuta(sistemaCon(haciaEscala, yaPartio)));
    }

    @Test
    void elAlmacenLlenoDelOrigenImpideNuevasRutas() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, DESTINO, 12, 14, 5));
        sistema.getAeropuertos().get(ORIGEN - 1).setCapacidadTotalAlmacen(2);

        assertNotNull(buscarRuta(sistema));
        assertNotNull(buscarRuta(sistema));
        assertNull(buscarRuta(sistema), "El almacén de origen ya está lleno");
    }

    @Test
    void eligeElVueloDirectoQueLlegaAntes() {
        Vuelo tarde = vuelo(ORIGEN, DESTINO, 18, 20, 5);
        Vuelo temprano = vuelo(ORIGEN, DESTINO, 9, 11, 1);
        Vuelo mediodia = vuelo(ORIGEN, DESTINO, 12, 14, 5);
        SistemaVuelos sistema = sistemaCon(tarde, temprano, mediodia);

        assertEquals(List.of(temprano), buscarRuta(sistema));
        assertEquals(List.of(mediodia), buscarRuta(sistema), "Con el primero lleno, toca el siguiente en llegar");
    }

    @Test
    void eligeTambienElPrimerVueloEnCadaEscala() {
        Vuelo tarde = vuelo(ORIGEN, ESCALA, 12, 13, 5);
        Vuelo temprano = vuelo(ORIGEN, ESCALA, 9, 10, 5);
        Vuelo conexionTarde = vuelo(ESCALA, DESTINO, 18, 20, 5);
        Vuelo conexionTemprana = vuelo(ESCALA, DESTINO, 11, 13, 5);

        assertEquals(List.of(temprano, conexionTemprana),
                buscarRuta(sistemaCon(tarde, temprano, conexionTarde, conexionTemprana)));
    }

    @Test
    void unVueloMasRapidoQueSaleDespuesNoHacePerderLaConexion() {
        Vuelo lento = vuelo(ORIGEN, ESCALA, 9, 20, 5);
        Vuelo rapido = vuelo(ORIGEN, ESCALA, 10, 12, 5);
        Vuelo conexion = vuelo(ESCALA, DESTINO, 14, 16, 5);

        assertEquals(List.of(rapido, conexion), buscarRuta(sistemaCon(lento, rapido, conexion)));
    }

    @Test
    void unEnvioRechazadoAMediasLiberaVuelosYAlmacenes() {
        Vuelo haciaEscala = vuelo(ORIGEN, ESCALA, 9, 11, 10);
        Vuelo primero = vuelo(ESCALA, DESTINO, 13, 15, 2);
        Vuelo segundo = vuelo(ESCALA, DESTINO, 16, 18, 2);
        SistemaVuelos sistema = sistemaCon(haciaEscala, primero, segundo);

        Envio previo = procesarEnvio(sistema, 1);
        assertEquals("Planificado", previo.getEstado());
        var origenAntes = Map.copyOf(ocupacion(sistema, ORIGEN));
        var escalaAntes = Map.copyOf(ocupacion(sistema, ESCALA));

        Envio rechazado = procesarEnvio(sistema, 4);

        assertEquals("Rechazado", rechazado.getEstado());
        for (Paquete paquete : rechazado.getPaquetes()) {
            assertEquals("Rechazado", paquete.getEstado());
            assertNull(paquete.getVuelos());
        }
        assertEquals(9, haciaEscala.getCapacidadDisponible());
        assertEquals(1, primero.getCapacidadDisponible());
        assertEquals(2, segundo.getCapacidadDisponible());
        assertEquals(origenAntes, ocupacion(sistema, ORIGEN));
        assertEquals(escalaAntes, ocupacion(sistema, ESCALA));
        assertEquals("Planificado", procesarEnvio(sistema, 2).getEstado(), "El espacio liberado se puede volver a usar");
    }

    @Test
    void unEnvioDeVariosPaquetesDescuentaTodosYSePuedeDividir() {
        Vuelo primero = vuelo(ORIGEN, DESTINO, 9, 11, 3);
        Vuelo segundo = vuelo(ORIGEN, DESTINO, 12, 14, 3);
        SistemaVuelos sistema = sistemaCon(primero, segundo);

        assertEquals("Planificado", procesarEnvio(sistema, 2).getEstado());
        assertEquals(1, primero.getCapacidadDisponible());

        Envio dividido = procesarEnvio(sistema, 4);
        assertEquals("Planificado", dividido.getEstado());
        assertEquals(0, primero.getCapacidadDisponible());
        assertEquals(0, segundo.getCapacidadDisponible());
    }

    @Test
    void elAlmacenDeLaEscalaTambienLimitaLosPaquetes() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 10), vuelo(ESCALA, DESTINO, 13, 15, 10));
        sistema.getAeropuertos().get(ESCALA - 1).setCapacidadTotalAlmacen(2);

        assertEquals("Rechazado", procesarEnvio(sistema, 3).getEstado());
        assertEquals("Planificado", procesarEnvio(sistema, 2).getEstado());
        assertEquals(Map.of(DESPACHO.withHour(11), 2, DESPACHO.withHour(12), 2, DESPACHO.withHour(13), 2),
                ocupacion(sistema, ESCALA));
    }

    @Test
    void elAlmacenDeDestinoSinEspacioImpideLaRuta() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 5));
        sistema.getAeropuertos().get(DESTINO - 1).setCapacidadTotalAlmacen(0);

        assertNull(buscarRuta(sistema));
    }

    @Test
    void conElDestinoLlenoEligeUnVueloQueLlegueCuandoHayaEspacio() {
        Vuelo primero = vuelo(ORIGEN, DESTINO, 9, 11, 5);
        Vuelo segundo = vuelo(ORIGEN, DESTINO, 12, 14, 5);
        SistemaVuelos sistema = sistemaCon(primero, segundo);
        sistema.getAeropuertos().get(DESTINO - 1).setCapacidadTotalAlmacen(1);

        assertEquals(List.of(primero), buscarRuta(sistema));
        assertEquals(List.of(segundo), buscarRuta(sistema));
        assertNull(buscarRuta(sistema));
    }

    @Test
    void registraLosPaquetesEnElDestinoHastaQueSeRecogen() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5), vuelo(ESCALA, DESTINO, 13, 15, 5));

        assertEquals("Planificado", procesarEnvio(sistema, 3).getEstado());

        assertEquals(Map.of(DESPACHO.withHour(15), 3, DESPACHO.withHour(16), 3), ocupacion(sistema, DESTINO));
    }

    @Test
    void unEnvioRechazadoTambienLiberaElDestino() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 2));

        assertEquals("Rechazado", procesarEnvio(sistema, 3).getEstado());

        assertTrue(ocupacion(sistema, DESTINO).isEmpty());
        assertTrue(ocupacion(sistema, ORIGEN).isEmpty());
    }

    @Test
    void elDestinoDebeTenerSitioParaTodoElGrupo() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 10));
        sistema.getAeropuertos().get(DESTINO - 1).setCapacidadTotalAlmacen(2);

        assertNull(planificador.reservarRuta(ORIGEN, DESTINO, 3, DESPACHO, LIMITE, sistema));
        assertNotNull(planificador.reservarRuta(ORIGEN, DESTINO, 2, DESPACHO, LIMITE, sistema));
    }

    @Test
    void elDestinoTambienSeControlaDespuesDeUnaEscala() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5), vuelo(ESCALA, DESTINO, 13, 15, 5));
        sistema.getAeropuertos().get(DESTINO - 1).setCapacidadTotalAlmacen(0);

        assertNull(buscarRuta(sistema));
    }

    @Test
    void elDestinoDebeTenerSitioDuranteTodaLaEspera() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 5));
        Aeropuerto destino = sistema.getAeropuertos().get(DESTINO - 1);
        destino.setCapacidadTotalAlmacen(1);
        destino.registrarAlmacenamiento(DESPACHO.withHour(12), DESPACHO.withHour(12), 1);

        assertNull(buscarRuta(sistema), "A las 11 hay sitio, pero a las 12 ya no");
    }

    @Test
    void unVueloQueLlegaFueraDePlazoNoSirve() {
        Vuelo tarde = new Vuelo(120, 5, LIMITE.minusHours(1), LIMITE.plusHours(1), ORIGEN, DESTINO, "Confirmado");

        assertNull(buscarRuta(sistemaCon(tarde)));
    }

    @Test
    void llegarJustoAlVencerElPlazoNoSirve() {
        assertNull(buscarRuta(sistemaCon(new Vuelo(120, 5, LIMITE.minusHours(2), LIMITE, ORIGEN, DESTINO, "Confirmado"))));
    }

    @Test
    void noSePuedeCambiarDeVueloEnElMismoMinuto() {
        assertNull(buscarRuta(sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5), vuelo(ESCALA, DESTINO, 11, 13, 5))));
    }

    @Test
    void unEnvioDivididoReuneLosVuelosYLaLlegadaDeSusPaquetes() {
        Vuelo primero = vuelo(ORIGEN, DESTINO, 9, 11, 2);
        Vuelo segundo = vuelo(ORIGEN, DESTINO, 12, 14, 2);

        Envio envio = procesarEnvio(sistemaCon(primero, segundo), 3);

        assertEquals("Planificado", envio.getEstado());
        assertEquals(List.of(primero, segundo), envio.getVuelos());
        assertEquals(segundo.getHoraLlegada(), envio.getHoraRealLlegadaDestino());
        assertEquals(List.of(11, 11, 14), envio.getPaquetes().stream()
                .map(paquete -> paquete.getHoraRealLlegadaDestino().getHour()).toList());
    }

    @Test
    void sinUnAeropuertoLosDemasConservanSuAlmacen() {
        SistemaVuelos sistema = new SistemaVuelos();
        List<Aeropuerto> activos = new ArrayList<>(sistemaCon().getAeropuertos());
        activos.remove(ESCALA - 1);
        sistema.cargarAeropuertosDesdeBD(activos);
        sistema.cargarVuelosDesdeBD(List.of(vuelo(ORIGEN, ESCALA, 9, 10, 5), vuelo(ESCALA, DESTINO, 11, 12, 5),
                vuelo(ORIGEN, DESTINO, 13, 15, 5)));

        List<Vuelo> ruta = buscarRuta(sistema);

        assertEquals(1, ruta.size(), "No se puede hacer escala en un aeropuerto desactivado");
        for (Aeropuerto aeropuerto : activos) {
            boolean usado = aeropuerto.getIdAeropuerto() == ORIGEN || aeropuerto.getIdAeropuerto() == DESTINO;
            assertEquals(usado, !aeropuerto.getAlmacenamientoPorIntervalo().isEmpty(), aeropuerto.getNombre());
        }
    }

    @Test
    void unEnvioAlMismoAeropuertoSeRechaza() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 5));

        assertNull(planificador.reservarRuta(ORIGEN, ORIGEN, 1, DESPACHO, LIMITE, sistema));
    }

    @Test
    void siHayVuelosPeroVanLlenosFaltaEspacio() {
        assertEquals(MotivoRechazo.SIN_ESPACIO,
                procesarEnvio(sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 2)), 3).getMotivoRechazo());
        assertEquals(MotivoRechazo.SIN_ESPACIO, procesarEnvio(
                sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5), vuelo(ESCALA, DESTINO, 13, 15, 2)), 3).getMotivoRechazo());

        SistemaVuelos almacenLleno = sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 5));
        almacenLleno.getAeropuertos().get(DESTINO - 1).setCapacidadTotalAlmacen(0);
        assertEquals(MotivoRechazo.SIN_ESPACIO, procesarEnvio(almacenLleno, 1).getMotivoRechazo());
    }

    @Test
    void siNingunVueloLlegaATiempoFaltanVuelos() {
        Vuelo tarde = new Vuelo(120, 5, LIMITE.minusHours(2), LIMITE, ORIGEN, DESTINO, "Confirmado");
        for (SistemaVuelos sistema : List.of(sistemaCon(), sistemaCon(tarde), sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5)),
                sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5), vuelo(ESCALA, DESTINO, 11, 13, 5)))) {
            Envio envio = procesarEnvio(sistema, 1);
            assertEquals("Rechazado", envio.getEstado());
            assertEquals(MotivoRechazo.SIN_VUELOS, envio.getMotivoRechazo());
        }
    }

    @Test
    void paraSaberSiHayVuelosCuentaLaLlegadaMasTempranaALaEscala() {
        Envio envio = procesarEnvio(sistemaCon(vuelo(ORIGEN, ESCALA, 9, 20, 5), vuelo(ORIGEN, ESCALA, 10, 12, 5),
                vuelo(ESCALA, DESTINO, 14, 16, 0)), 1);

        assertEquals(MotivoRechazo.SIN_ESPACIO, envio.getMotivoRechazo());
    }

    @Test
    void unEnvioRechazadoNoConservaUnaHoraDeLlegada() {
        SistemaVuelos sistema = sistemaCon();
        Envio envio = new Envio("TRACK", "1", 1, sistema.getAeropuertos().get(ORIGEN - 1), DESPACHO,
                sistema.getAeropuertos().get(DESTINO - 1), LIMITE, LIMITE, "Pendiente", true, false, DESPACHO);
        Paquete paquete = new Paquete();
        paquete.cargarDatosDesdeEnvio(envio, 1);
        envio.setPaquetes(new ArrayList<>(List.of(paquete)));

        planificador.procesarEnvio(envio, sistema);

        assertNull(paquete.getHoraRealLlegadaDestino());
        assertNull(envio.getHoraRealLlegadaDestino());
    }

    @Test
    void unEnvioDivididoLlegaConSuUltimoPaquete() {
        Envio envio = procesarEnvio(sistemaCon(vuelo(ORIGEN, DESTINO, 9, 20, 1), vuelo(ORIGEN, DESTINO, 10, 12, 1)), 2);

        assertEquals(DESPACHO.withHour(20), envio.getHoraRealLlegadaDestino(), "El primero en salir es el último en llegar");
    }

    @Test
    void cadaPaqueteTieneSuHoraDeLlegada() {
        for (Paquete paquete : procesarEnvio(sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 5)), 2).getPaquetes()) {
            assertEquals(DESPACHO.withHour(11), paquete.getHoraRealLlegadaDestino());
        }
    }

    @Test
    void volverAlMismoAeropuertoNoEsFaltaDeEspacio() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5), vuelo(ESCALA, ORIGEN, 13, 15, 5));

        assertFalse(sistema.hayVuelosATiempo(ORIGEN, ORIGEN, DESPACHO, LIMITE));
    }

    @Test
    void unEnvioPlanificadoNoTieneMotivoDeRechazo() {
        assertNull(procesarEnvio(sistemaCon(vuelo(ORIGEN, DESTINO, 9, 11, 5)), 1).getMotivoRechazo());
    }

    @Test
    void usaUnaEscalaSiLlegaAntesQueElVueloDirecto() {
        Vuelo directo = vuelo(ORIGEN, DESTINO, 18, 22, 5);
        Vuelo haciaEscala = vuelo(ORIGEN, ESCALA, 9, 11, 5);
        Vuelo desdeEscala = vuelo(ESCALA, DESTINO, 12, 14, 5);

        assertEquals(List.of(haciaEscala, desdeEscala), buscarRuta(sistemaCon(directo, haciaEscala, desdeEscala)));
    }

    protected Envio procesarEnvio(SistemaVuelos sistema, int cantidadPaquetes) {
        Envio envio = new Envio("TRACK", "1", cantidadPaquetes, sistema.getAeropuertos().get(ORIGEN - 1), DESPACHO,
                sistema.getAeropuertos().get(DESTINO - 1), null, LIMITE, "Pendiente", true, false, DESPACHO);
        List<Paquete> paquetes = new ArrayList<>();
        for (int i = 1; i <= cantidadPaquetes; i++) {
            Paquete paquete = new Paquete();
            paquete.cargarDatosDesdeEnvio(envio, i);
            paquetes.add(paquete);
        }
        envio.setPaquetes(paquetes);
        return planificador.procesarEnvio(envio, sistema);
    }

    protected static Map<LocalDateTime, Integer> ocupacion(SistemaVuelos sistema, int aeropuerto) {
        return sistema.getAeropuertos().get(aeropuerto - 1).getAlmacenamientoPorIntervalo();
    }

    protected List<Vuelo> buscarRuta(SistemaVuelos sistema) {
        return planificador.reservarRuta(ORIGEN, DESTINO, 1, DESPACHO, LIMITE, sistema);
    }

    protected static Vuelo vuelo(int origen, int destino, int horaSalida, int horaLlegada, int capacidad) {
        return new Vuelo((horaLlegada - horaSalida) * 60, capacidad, DESPACHO.withHour(horaSalida),
                DESPACHO.withHour(horaLlegada), origen, destino, "Confirmado");
    }

    protected static SistemaVuelos sistemaCon(Vuelo... vuelos) {
        SistemaVuelos sistema = new SistemaVuelos();
        List<Aeropuerto> aeropuertos = new ArrayList<>();
        for (int id = 1; id <= SistemaVuelos.NUM_AEROPUERTOS; id++) {
            aeropuertos.add(new Aeropuerto(id, "0", "Aeropuerto " + id, "A" + id, 1000, 0, 0, true, "America", "Pais"));
        }
        sistema.cargarAeropuertosDesdeBD(aeropuertos);
        sistema.cargarVuelosDesdeBD(List.of(vuelos));
        return sistema;
    }
}
