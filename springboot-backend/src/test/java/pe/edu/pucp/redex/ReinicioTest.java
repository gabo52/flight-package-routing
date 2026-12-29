package pe.edu.pucp.redex;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.CleanupMode;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.VueloRepository;
import pe.edu.pucp.redex.service.CargaDatosService;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReinicioTest {
    @TempDir(cleanup = CleanupMode.NEVER)
    Path carpeta;

    @Test
    void losDatosSeConservanAlReiniciar() {
        try (ConfigurableApplicationContext aplicacion = arrancar()) {
            aplicacion.getBean(CargaDatosService.class).recargar(LocalDate.of(2024, 6, 16), 0);
        }
        try (ConfigurableApplicationContext aplicacion = arrancar()) {
            assertEquals(30, aplicacion.getBean(AeropuertoRepository.class).count());
            assertEquals(2866, aplicacion.getBean(VueloRepository.class).count());
        }
    }

    private ConfigurableApplicationContext arrancar() {
        return SpringApplication.run(SpringbootBackendApplication.class, "--server.port=0",
                "--spring.datasource.url=jdbc:sqlite:" + carpeta.resolve("reinicio.db"));
    }
}
