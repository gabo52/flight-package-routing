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

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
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
        String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt";
        String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v4.txt";
        //Debemos borrar todos los vuelos existentes, y con ellos los envíos que los usaban
        envioService.eliminarTodos();
        vueloService.eliminarTodosBD();
        sistemaVuelos.cargarDatosBD(pathAeropuertos, pathVuelos,dia,numDias);
        System.out.println("Vuelos cargados dese el dia " + dia + " hasta el dia " + dia.plusDays(numDias));

        return "Datos cargados con éxito";
    }

    //USAR ESTE
    @PostMapping("/cargarDatosSimulacionColapso/{dia}/{numeroDias}")
    public String cargarDatos(@RequestParam("file") MultipartFile file,
                              @PathVariable("dia") LocalDate dia,
                              @PathVariable("numeroDias") int numDias) {
        String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt";
        String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v4.txt";
        //Debemos borrar todos los vuelos existentes, y con ellos los envíos que los usaban
        envioService.eliminarTodos();
        vueloService.eliminarTodosBD();
        LocalDate diaInicioSimulacion = LocalDate.of(dia.getYear(),dia.getMonth(),dia.getDayOfMonth());
        sistemaVuelos.cargarDatosBD(pathAeropuertos, pathVuelos,diaInicioSimulacion,numDias);
 
        List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
        List<Envio> enviosNoProcesados;
        try {
            // Leer envíos desde el archivo MultipartFile
            leerEnviosMultipartfile(file,aeropuertos);

        } catch (Exception e) {
            e.printStackTrace();
            return "Error al leer el archivo de envíos.";
        }
        return "Datos cargados para simulacion colapso, dia inicial: " + dia;
    }

    private List<Envio>  leerEnviosMultipartfile(MultipartFile file,List<Aeropuerto> aeropuertos){
        try(BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))){
            List<Envio> enviosNoProcesados = new ArrayList<>();
            String linea;
            int contadorEnvios = 0;
            int contadorBatch = 0;
            while((linea = br.readLine())!= null){
                Envio envioDesdeLinea = LectorArchivos.leerEnvioDesdeLinea(linea,aeropuertos);
                if(envioDesdeLinea != null){
                    enviosNoProcesados.add(envioDesdeLinea);
                    contadorEnvios++;
                    if(contadorEnvios % 50000 == 0){
                        envioService.procesarEnviosSimulacion(enviosNoProcesados);
                        enviosNoProcesados.clear();
                        System.gc();
                        contadorBatch++;
                        System.out.println("Batch de envio nro "+ contadorBatch + " cargado.");
                    }
                }
            }

            if(!enviosNoProcesados.isEmpty()){
                envioService.procesarEnviosSimulacion(enviosNoProcesados);
            }
            System.out.println(contadorEnvios + " envios guardados");
            return enviosNoProcesados;
        }catch (Exception e){
            System.err.println("Error al leer el archivo: " + e.getMessage());
            return null;
        }
    }
}
