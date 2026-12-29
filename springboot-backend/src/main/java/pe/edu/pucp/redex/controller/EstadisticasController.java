package pe.edu.pucp.redex.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.pucp.redex.dto.Estadisticas.EstadisticasDTO;
import pe.edu.pucp.redex.dto.Estadisticas.ResumenDTO;
import pe.edu.pucp.redex.service.EstadisticasService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@RestController
@RequestMapping("/estadisticas")
public class EstadisticasController {
    private final EstadisticasService estadisticasService;

    public EstadisticasController(EstadisticasService estadisticasService) {
        this.estadisticasService = estadisticasService;
    }

    /*Función que resume la operación para la página de inicio*/
    @GetMapping("/resumen")
    public ResumenDTO resumir() {
        return estadisticasService.resumir(LocalDateTime.now(ZoneOffset.UTC));
    }

    /*Función que calcula los datos del panel. Sin fechas, usa todos los envíos*/
    @GetMapping()
    public EstadisticasDTO calcular(@RequestParam(value = "desde", required = false) LocalDate desde,
                                    @RequestParam(value = "hasta", required = false) LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El periodo termina antes de empezar.");
        }
        return estadisticasService.calcular(desde, hasta);
    }
}
