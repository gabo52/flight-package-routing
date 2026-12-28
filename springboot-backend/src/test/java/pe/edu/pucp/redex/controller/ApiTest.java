package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatusCode;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/** Arranca la aplicación con su propia base de datos y reúne las peticiones comunes de las pruebas. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:sqlite:target/redex-api-test.db")
abstract class ApiTest {
    protected static final HttpStatusCode OK = HttpStatusCode.valueOf(200);

    @Autowired
    protected TestRestTemplate cliente;

    protected HttpStatusCode cargarDatos() {
        return cliente.postForEntity("/cargarDatosDesdeArchivosVuelosAeropuerto/2024-06-16/3", null, String.class)
                .getStatusCode();
    }

    /** Envía desde Bogotá (SKBO) hacia Lima (SPIM) el 17/06/2024 a las 10:00, 15:00 GMT. */
    protected HttpStatusCode planificarEnvio(int numero, int paquetes) {
        String linea = "SKBO-%09d-20240617-10:00-SPIM:%02d".formatted(numero, paquetes);
        MultiValueMap<String, Object> cuerpo = new LinkedMultiValueMap<>();
        cuerpo.add("files", new ByteArrayResource(linea.getBytes()) {
            @Override
            public String getFilename() {
                return "envios.txt";
            }
        });
        return cliente.postForEntity("/envios/cargarVariosArchivosYProcesar?hini=2024-06-17T10:00:00",
                cuerpo, String.class).getStatusCode();
    }
}
