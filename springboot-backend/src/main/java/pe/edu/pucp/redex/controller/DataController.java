package pe.edu.pucp.redex.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.pucp.redex.service.CargaDatosService;

import java.io.IOException;
import java.time.LocalDate;

@RestController
public class DataController {
    private final CargaDatosService cargaDatosService;

    public DataController(CargaDatosService cargaDatosService) {
        this.cargaDatosService = cargaDatosService;
    }

/*------------------*/
/*---Método POST---*/
    /*Función para cargar datos desde archivos de vuelos y aeropuerto con una determinada fecha*/
    @PostMapping("/cargarDatosDesdeArchivosVuelosAeropuerto/{dia}/{numeroDias}")
    public String cargarDatos(@PathVariable("dia") LocalDate dia,
                              @PathVariable("numeroDias") int numDias) {
        validarDias(numDias);
        cargaDatosService.recargar(dia, numDias);
        System.out.println("Vuelos cargados dese el dia " + dia + " hasta el dia " + dia.plusDays(numDias));

        return "Datos cargados con éxito";
    }

    //USAR ESTE
    @PostMapping("/cargarDatosSimulacionColapso/{dia}/{numeroDias}")
    public String cargarDatos(@RequestParam("file") MultipartFile file,
                              @PathVariable("dia") LocalDate dia,
                              @PathVariable("numeroDias") int numDias) {
        validarDias(numDias);
        try {
            cargaDatosService.recargarConEnvios(dia, numDias, file.getInputStream());
        } catch (IOException | RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No se pudieron cargar los datos. Los anteriores no han cambiado.", e);
        }
        return "Datos cargados para simulacion colapso, dia inicial: " + dia;
    }

    private static void validarDias(int numDias) {
        if (numDias < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El número de días no puede ser negativo.");
        }
    }
}
