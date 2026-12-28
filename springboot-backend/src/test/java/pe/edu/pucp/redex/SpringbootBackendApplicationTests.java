package pe.edu.pucp.redex;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Base de datos propia: la aplicación recrea las tablas al arrancar y borraría redex.db
@SpringBootTest(properties = "spring.datasource.url=jdbc:sqlite:target/redex-test.db")
class SpringbootBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
