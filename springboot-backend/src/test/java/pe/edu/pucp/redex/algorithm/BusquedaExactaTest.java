package pe.edu.pucp.redex.algorithm;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BusquedaExactaTest extends PlanificadorTest {
    private static final int OTRO = 4;

    BusquedaExactaTest() {
        super(new BusquedaExacta());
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

    @Test
    void encuentraLoMismoQueProbarTodasLasRutas() {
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

            List<Vuelo> esperada = probarTodas(sistema, vuelos, new ArrayList<>(), null);
            List<Vuelo> encontrada = new BusquedaExacta().buscarRuta(ORIGEN, DESTINO, 1, DESPACHO, LIMITE, sistema);

            assertEquals(esperada == null, encontrada == null, "caso " + caso);
            if (esperada != null) {
                conRuta++;
                assertEquals(llegada(esperada), llegada(encontrada), "caso " + caso);
                assertEquals(esperada.size(), encontrada.size(), "caso " + caso);
            }
        }
        assertTrue(conRuta > 50 && conRuta < 250, "Los casos deben ser variados: " + conRuta);
    }

    // Fuerza bruta: recorre todas las rutas válidas sin repetir aeropuerto
    private static List<Vuelo> probarTodas(SistemaVuelos sistema, List<Vuelo> vuelos, List<Vuelo> ruta, List<Vuelo> mejor) {
        int actual = ruta.isEmpty() ? ORIGEN : ruta.get(ruta.size() - 1).getDestino();
        if (actual == DESTINO) {
            boolean mejora = mejor == null || llegada(ruta).isBefore(llegada(mejor))
                    || (llegada(ruta).equals(llegada(mejor)) && ruta.size() < mejor.size());
            return mejora ? new ArrayList<>(ruta) : mejor;
        }
        LocalDateTime desde = ruta.isEmpty() ? DESPACHO : llegada(ruta);
        for (Vuelo vuelo : vuelos) {
            boolean repite = vuelo.getDestino() == ORIGEN
                    || ruta.stream().anyMatch(anterior -> anterior.getDestino() == vuelo.getDestino());
            if (vuelo.getOrigen() == actual && !repite && sistema.admite(vuelo, DESTINO, desde, 1, LIMITE)) {
                ruta.add(vuelo);
                mejor = probarTodas(sistema, vuelos, ruta, mejor);
                ruta.remove(ruta.size() - 1);
            }
        }
        return mejor;
    }

    private static LocalDateTime llegada(List<Vuelo> ruta) {
        return ruta.get(ruta.size() - 1).getHoraLlegada();
    }
}
