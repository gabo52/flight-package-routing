package pe.edu.pucp.redex.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
public class DBConfig {
    @Bean
    public DataSource dataSource(@Value("${spring.datasource.url}") String url) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setUrl(url);
        // Con WAL se puede consultar mientras otra petición guarda una carga grande
        Properties opciones = new Properties();
        opciones.setProperty("journal_mode", "WAL");
        dataSource.setConnectionProperties(opciones);
        return dataSource;
    }
}
