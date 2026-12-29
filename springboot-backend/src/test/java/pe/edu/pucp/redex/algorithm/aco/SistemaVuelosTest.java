package pe.edu.pucp.redex.algorithm.aco;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SistemaVuelosTest {
    private static final String AEROPUERTOS = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt";

    @Test
    void pasaLasHorasLocalesDelArchivoAGmt() {
        List<Vuelo> vuelos = new ArrayList<>();

        // Bogotá está en GMT-5 y Ámsterdam, en GMT+2
        new SistemaVuelos().agregarVuelo("SKBO-EHAM-10:00-06:00-300", LectorArchivos.LeerAeropuertos(AEROPUERTOS),
                0, true, vuelos, LocalDate.of(2024, 6, 16));

        assertEquals(LocalDateTime.of(2024, 6, 16, 15, 0), vuelos.get(0).getHoraSalida());
        assertEquals(LocalDateTime.of(2024, 6, 17, 4, 0), vuelos.get(0).getHoraLlegada());
    }
}
