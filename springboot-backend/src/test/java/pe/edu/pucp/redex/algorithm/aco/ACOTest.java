package pe.edu.pucp.redex.algorithm.aco;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.redex.model.Aeropuerto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ACOTest {
    private static final int ORIGEN = 1;
    private static final int ESCALA = 2;
    private static final int DESTINO = 3;
    private static final LocalDateTime DESPACHO = LocalDateTime.of(2024, 1, 3, 8, 0);
    private static final LocalDateTime LIMITE = DESPACHO.plusDays(1);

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
    void eligeElVueloDirectoQueSaleAntes() {
        Vuelo tarde = vuelo(ORIGEN, DESTINO, 18, 20, 5);
        Vuelo temprano = vuelo(ORIGEN, DESTINO, 9, 11, 1);
        Vuelo mediodia = vuelo(ORIGEN, DESTINO, 12, 14, 5);
        SistemaVuelos sistema = sistemaCon(tarde, temprano, mediodia);

        assertEquals(List.of(temprano), buscarRuta(sistema));
        assertEquals(List.of(mediodia), buscarRuta(sistema), "Con el primero lleno, toca el siguiente en salir");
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

    private static List<Vuelo> buscarRuta(SistemaVuelos sistema) {
        return ACO.findRoute(ORIGEN, DESTINO, 1, DESPACHO, LIMITE, sistema);
    }

    private static Vuelo vuelo(int origen, int destino, int horaSalida, int horaLlegada, int capacidad) {
        return new Vuelo((horaLlegada - horaSalida) * 60, capacidad, DESPACHO.withHour(horaSalida),
                DESPACHO.withHour(horaLlegada), origen, destino, "Confirmado");
    }

    private static SistemaVuelos sistemaCon(Vuelo... vuelos) {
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
