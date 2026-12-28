package pe.edu.pucp.redex.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AeropuertoTest {
    private static final LocalDateTime OCHO = LocalDateTime.of(2024, 1, 3, 8, 0);

    @Test
    void rechazaPaquetesQueSuperanLaCapacidadDelAlmacen() {
        Aeropuerto aeropuerto = aeropuertoConCapacidad(10);
        aeropuerto.registrarAlmacenamiento(OCHO, OCHO.plusHours(2), 8);

        assertTrue(aeropuerto.verificarDisponibilidadAlmacenamiento(OCHO, OCHO.plusHours(2), 2));
        assertFalse(aeropuerto.verificarDisponibilidadAlmacenamiento(OCHO, OCHO.plusHours(2), 3));
    }

    @Test
    void elAlmacenVuelveAEstarDisponibleFueraDelIntervaloOcupado() {
        Aeropuerto aeropuerto = aeropuertoConCapacidad(10);
        aeropuerto.registrarAlmacenamiento(OCHO, OCHO.plusHours(2), 10);

        assertTrue(aeropuerto.verificarDisponibilidadAlmacenamiento(OCHO.plusHours(3), OCHO.plusHours(5), 10));
    }

    @Test
    void cuentaTambienLaUltimaHoraParcial() {
        Aeropuerto aeropuerto = aeropuertoConCapacidad(10);
        aeropuerto.registrarAlmacenamiento(OCHO.plusMinutes(50), OCHO.plusHours(2).plusMinutes(10), 10);

        assertEquals(Map.of(OCHO, 10, OCHO.plusHours(1), 10, OCHO.plusHours(2), 10),
                aeropuerto.getAlmacenamientoPorIntervalo());
        assertFalse(aeropuerto.verificarDisponibilidadAlmacenamiento(
                OCHO.plusHours(2).plusMinutes(5), OCHO.plusHours(2).plusMinutes(30), 1));
    }

    private static Aeropuerto aeropuertoConCapacidad(int capacidad) {
        return new Aeropuerto(1, "0", "Aeropuerto", "A1", capacidad, 0, 0, true, "America", "Pais");
    }
}
