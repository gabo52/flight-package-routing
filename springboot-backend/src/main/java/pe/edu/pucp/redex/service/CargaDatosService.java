package pe.edu.pucp.redex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Sustituye los datos de la aplicación. Cada carga es una sola transacción: si algo falla, no cambia nada. */
@Service
public class CargaDatosService {
    private static final String AEROPUERTOS = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt";
    private static final String VUELOS = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v4.txt";
    private static final int ENVIOS_POR_LOTE = 50000;

    private final SistemaVuelos sistemaVuelos;
    private final AeropuertoService aeropuertoService;
    private final EnvioService envioService;
    private final VueloService vueloService;

    public CargaDatosService(SistemaVuelos sistemaVuelos, AeropuertoService aeropuertoService,
                             EnvioService envioService, VueloService vueloService) {
        this.sistemaVuelos = sistemaVuelos;
        this.aeropuertoService = aeropuertoService;
        this.envioService = envioService;
        this.vueloService = vueloService;
    }

    /** Carga aeropuertos y vuelos, y borra los envíos porque sus vuelos dejan de existir. */
    @Transactional
    public void recargar(LocalDate dia, int numDias) {
        envioService.eliminarTodos();
        vueloService.eliminarTodosBD();
        sistemaVuelos.cargarDatosBD(AEROPUERTOS, VUELOS, dia, numDias);
    }

    @Transactional(rollbackFor = Exception.class)
    public void recargarConEnvios(LocalDate dia, int numDias, InputStream archivoEnvios) throws IOException {
        recargar(dia, numDias);

        List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
        List<Envio> envios = new ArrayList<>();
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(archivoEnvios))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                Envio envio = LectorArchivos.leerEnvioDesdeLinea(linea, aeropuertos);
                if (envio != null) {
                    envios.add(envio);
                }
                if (envios.size() == ENVIOS_POR_LOTE) {
                    envioService.procesarEnviosSimulacion(envios);
                    envios.clear();
                }
            }
        }
        if (!envios.isEmpty()) {
            envioService.procesarEnviosSimulacion(envios);
        }
    }
}
