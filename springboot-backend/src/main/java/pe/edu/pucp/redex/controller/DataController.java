package pe.edu.pucp.redex.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;

@RestController
public class DataController {

    private final SistemaVuelos sistemaVuelos;

    public DataController(SistemaVuelos sistemaVuelos) {
        this.sistemaVuelos = sistemaVuelos;
    }

    @PostMapping("/cargarDatos")
    public String cargarDatos() {
        String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt";
        String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v3.txt";
        sistemaVuelos.cargarDatosBD(pathAeropuertos, pathVuelos, 3);
        return "Datos cargados con éxito";
    }
}
