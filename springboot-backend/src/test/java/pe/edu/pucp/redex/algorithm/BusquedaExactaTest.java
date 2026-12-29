package pe.edu.pucp.redex.algorithm;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BusquedaExactaTest extends PlanificadorTest {
    private static final int OTRO = 4;

    private static final Duration MEDIA_HORA = Duration.ofMinutes(30);

    BusquedaExactaTest() {
        super(new BusquedaExacta(MEDIA_HORA));
    }

    @Test
    void soloHaceEscalaSiAdelantaMasDelMinimo() {
        assertEquals(1, vuelosSiElDirectoLlegaDespues(MEDIA_HORA, 29));
        assertEquals(1, vuelosSiElDirectoLlegaDespues(MEDIA_HORA, 30));
        assertEquals(2, vuelosSiElDirectoLlegaDespues(MEDIA_HORA, 31));
        assertEquals(2, vuelosSiElDirectoLlegaDespues(Duration.ZERO, 1));
    }

    @Test
    void haceEscalaAunqueAhorrePocoSiElDirectoNoTieneSitio() {
        Vuelo directo = vuelo(ORIGEN, DESTINO, 13, 15, 0);
        Vuelo haciaEscala = vuelo(ORIGEN, ESCALA, 9, 10, 5);
        Vuelo desdeEscala = vuelo(ESCALA, DESTINO, 12, 15, 5);

        assertEquals(List.of(haciaEscala, desdeEscala), buscarRuta(sistemaCon(directo, haciaEscala, desdeEscala)));
    }

    // Con escala se llega a las 14:00; el directo, los minutos indicados después
    private static int vuelosSiElDirectoLlegaDespues(Duration ahorroMinimo, int minutos) {
        LocalDateTime llegada = DESPACHO.withHour(14).plusMinutes(minutos);
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, ESCALA, 9, 11, 5), vuelo(ESCALA, DESTINO, 12, 14, 5),
                new Vuelo(120, 5, llegada.minusHours(2), llegada, ORIGEN, DESTINO, "Confirmado"));
        return new BusquedaExacta(ahorroMinimo).buscarRuta(ORIGEN, DESTINO, 1, DESPACHO, LIMITE, sistema).size();
    }

    @Test
    void siLlegaALaMismaHoraPrefiereMenosVuelos() {
        Vuelo directo = vuelo(ORIGEN, DESTINO, 13, 15, 5);

        assertEquals(List.of(directo), buscarRuta(sistemaCon(
                vuelo(ORIGEN, ESCALA, 9, 10, 5), vuelo(ESCALA, DESTINO, 12, 15, 5), directo)));
    }

    @Test
    void noDaRodeosParaEsperar() {
        Vuelo haciaEscala = vuelo(ORIGEN, ESCALA, 9, 10, 5);
        Vuelo desdeEscala = vuelo(ESCALA, DESTINO, 18, 20, 5);

        assertEquals(List.of(haciaEscala, desdeEscala), buscarRuta(sistemaCon(haciaEscala, desdeEscala,
                vuelo(ESCALA, OTRO, 11, 12, 5), vuelo(OTRO, ESCALA, 13, 14, 5),
                vuelo(ESCALA, ORIGEN, 11, 12, 5), vuelo(ORIGEN, ESCALA, 13, 14, 5))));
    }

    @Test
    void noVuelveAUnAeropuertoPorDondeYaPaso() {
        SistemaVuelos sistema = sistemaCon(vuelo(ORIGEN, ESCALA, 9, 10, 5), vuelo(ESCALA, OTRO, 11, 12, 5),
                vuelo(OTRO, ESCALA, 15, 16, 5), vuelo(ESCALA, DESTINO, 17, 19, 5));
        sistema.getAeropuerto(ESCALA).setCapacidadTotalAlmacen(1);
        sistema.getAeropuerto(ESCALA).registrarAlmacenamiento(DESPACHO.withHour(13), DESPACHO.withHour(14), 1);

        assertNull(buscarRuta(sistema), "Con el almacén lleno, volar en círculo no es una forma de esperar");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 30, 90})
    void encuentraLoMismoQueProbarTodasLasRutas(int minutosPorEscala) {
        Duration ahorro = Duration.ofMinutes(minutosPorEscala);
        Random azar = new Random(7);
        int conRuta = 0;
        for (int caso = 0; caso < 300; caso++) {
            List<Vuelo> vuelos = new ArrayList<>();
            for (int i = 0; i < 14; i++) {
                int origen = 1 + azar.nextInt(5);
                int destino = 1 + (origen + azar.nextInt(4)) % 5;
                int salida = 8 + azar.nextInt(13);
                vuelos.add(vuelo(origen, destino, salida, salida + 1 + azar.nextInt(3), azar.nextInt(3)));
            }
            SistemaVuelos sistema = sistemaCon(vuelos.toArray(new Vuelo[0]));
            for (int id = 1; id <= 5; id++) {
                sistema.getAeropuerto(id).setCapacidadTotalAlmacen(3);
                LocalDateTime ocupado = DESPACHO.withHour(8 + azar.nextInt(14));
                sistema.getAeropuerto(id).registrarAlmacenamiento(ocupado, ocupado.plusHours(azar.nextInt(4)), 1 + azar.nextInt(3));
            }

            List<Vuelo> esperada = probarTodas(sistema, vuelos, ahorro, new ArrayList<>(), null);
            List<Vuelo> encontrada = new BusquedaExacta(ahorro).buscarRuta(ORIGEN, DESTINO, 1, DESPACHO, LIMITE, sistema);

            assertEquals(esperada == null, encontrada == null, "caso " + caso);
            if (esperada != null) {
                conRuta++;
                assertEquals(valoracion(esperada, ahorro), valoracion(encontrada, ahorro), "caso " + caso);
                assertEquals(esperada.size(), encontrada.size(), "caso " + caso);
            }
        }
        assertTrue(conRuta > 50 && conRuta < 250, "Los casos deben ser variados: " + conRuta);
    }

    // Fuerza bruta: recorre todas las rutas válidas sin repetir aeropuerto
    private static List<Vuelo> probarTodas(SistemaVuelos sistema, List<Vuelo> vuelos, Duration ahorro, List<Vuelo> ruta, List<Vuelo> mejor) {
        int actual = ruta.isEmpty() ? ORIGEN : ruta.get(ruta.size() - 1).getDestino();
        if (actual == DESTINO) {
            boolean mejora = mejor == null || valoracion(ruta, ahorro).isBefore(valoracion(mejor, ahorro))
                    || (valoracion(ruta, ahorro).equals(valoracion(mejor, ahorro)) && ruta.size() < mejor.size());
            return mejora ? new ArrayList<>(ruta) : mejor;
        }
        LocalDateTime desde = ruta.isEmpty() ? DESPACHO : llegada(ruta);
        for (Vuelo vuelo : vuelos) {
            boolean repite = vuelo.getDestino() == ORIGEN
                    || ruta.stream().anyMatch(anterior -> anterior.getDestino() == vuelo.getDestino());
            if (vuelo.getOrigen() == actual && !repite && sistema.admite(vuelo, DESTINO, desde, 1, LIMITE)) {
                ruta.add(vuelo);
                mejor = probarTodas(sistema, vuelos, ahorro, ruta, mejor);
                ruta.remove(ruta.size() - 1);
            }
        }
        return mejor;
    }

    private static LocalDateTime valoracion(List<Vuelo> ruta, Duration ahorro) {
        return llegada(ruta).plus(ahorro.multipliedBy(ruta.size() - 1));
    }

    private static LocalDateTime llegada(List<Vuelo> ruta) {
        return ruta.get(ruta.size() - 1).getHoraLlegada();
    }
}
