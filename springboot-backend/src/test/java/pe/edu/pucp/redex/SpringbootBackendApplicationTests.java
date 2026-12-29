package pe.edu.pucp.redex;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Base de datos propia, para no tocar los datos de redex.db
@SpringBootTest(properties = {"spring.datasource.url=jdbc:sqlite:target/redex-test.db", "spring.jpa.hibernate.ddl-auto=create-drop"})
class SpringbootBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
