package pe.edu.pucp.redex.config;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.redex.model.converters.LocalDateTimeAttributeConverter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;

class DBConfigTest {
    @Test
    void elCambioDeHoraDelEquipoNoAlteraLasHorasGuardadas() {
        TimeZone zona = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Europe/Madrid"));
            new DBConfig().dataSource("jdbc:sqlite::memory:");

            LocalDateTimeAttributeConverter conversor = new LocalDateTimeAttributeConverter();
            // En Madrid, las 02:00 del 28 de marzo de 2027 no existen: el reloj salta de la 01:59 a las 03:00
            List<LocalDateTime> horas = List.of(LocalDateTime.of(2027, 3, 28, 2, 0), LocalDateTime.of(2027, 3, 28, 3, 0));
            assertEquals(horas, horas.stream().map(conversor::convertToDatabaseColumn)
                    .map(conversor::convertToEntityAttribute).toList());
            assertNotEquals(conversor.convertToDatabaseColumn(horas.get(0)), conversor.convertToDatabaseColumn(horas.get(1)));
        } finally {
            TimeZone.setDefault(zona);
        }
    }

    @Test
    void conservaLaDiferenciaHorariaDelEquipo() {
        TimeZone zona = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
            new DBConfig().dataSource("jdbc:sqlite::memory:");

            // Las bases de datos que ya existen guardaron sus horas con esta diferencia
            assertEquals(-5 * 60 * 60 * 1000, TimeZone.getDefault().getRawOffset());
        } finally {
            TimeZone.setDefault(zona);
        }
    }
}
