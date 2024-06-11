package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.service.VueloService;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
public class DataController {
    private final SistemaVuelos sistemaVuelos;

    @Autowired
    private VueloService vueloService;

    public DataController(SistemaVuelos sistemaVuelos) {
        this.sistemaVuelos = sistemaVuelos;
    }

/*------------------*/
/*---Método POST---*/
    /*Función para cargar datos desde archivos de vuelos y aeropuerto con una determinada fecha*/
    @PostMapping("/cargarDatosDesdeArchivosVuelosAeropuerto/{dia}/{numeroDias}")
    public String cargarDatos(@PathVariable("dia") LocalDate dia,
                              @PathVariable("numeroDias") int numDias) {
        String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt";
        String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v3.txt";
        //Debemos borrar todos los vuelos existentes
        vueloService.eliminarTodosBD();
        sistemaVuelos.cargarDatosBD(pathAeropuertos, pathVuelos,dia,numDias);
        return "Datos cargados con éxito";
    }

}
