package pe.edu.pucp.redex.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.util.Properties;
import java.util.SimpleTimeZone;
import java.util.TimeZone;

@Configuration
public class DBConfig {
    @Bean
    public DataSource dataSource(@Value("${spring.datasource.url}") String url) {
        evitarCambioDeHora();
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setUrl(url);
        // Con WAL se puede consultar mientras otra petición guarda una carga grande
        Properties opciones = new Properties();
        opciones.setProperty("journal_mode", "WAL");
        dataSource.setConnectionProperties(opciones);
        return dataSource;
    }

    /**
     * Las horas son GMT, pero se guardan como si fueran del equipo. Donde hay cambio de hora, dos horas
     * distintas acabarían siendo la misma, así que se usa la zona del equipo sin él. No se pasa a GMT
     * porque desplazaría las horas de las bases de datos que ya existen.
     */
    private static void evitarCambioDeHora() {
        TimeZone zona = TimeZone.getDefault();
        TimeZone.setDefault(new SimpleTimeZone(zona.getRawOffset(), zona.getID()));
    }
}
