package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.service.AeropuertoService;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.service.VueloService;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
public class DataController {
    private final SistemaVuelos sistemaVuelos;

    @Autowired
    private VueloService vueloService;
    @Autowired
    private EnvioService envioService;
    @Autowired
    private AeropuertoService aeropuertoService;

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

    @PostMapping("/cargarDatosSimulacionColapso")
    public String cargarDatos(@RequestParam("file") MultipartFile file) {
        String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v1.completo.txt";
        String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v3.txt";
        //Debemos borrar todos los vuelos existentes
        vueloService.eliminarTodosBD();
        LocalDate diaInicioSimulacion = LocalDate.of(2024,2,1);
        sistemaVuelos.cargarDatosBD(pathAeropuertos, pathVuelos,diaInicioSimulacion,10*31);

        List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
        List<Envio> enviosNoProcesados;
        try {
            // Leer envíos desde el archivo MultipartFile
            enviosNoProcesados = LectorArchivos.LeerEnviosMultipartfile(file, aeropuertos);
        } catch (Exception e) {
            e.printStackTrace();
            return "Error al leer el archivo de envíos.";
        }

        enviosNoProcesados = envioService.procesarEnviosSimulacion(enviosNoProcesados);
        return "Datos cargados para simulacion colapso, dia inicial: 2 de febrero del 2024";
    }

}
