package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.dto.AeropuertoCapacidadDTO;
import pe.edu.pucp.redex.dto.AeropuertoDTO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.service.AeropuertoService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.io.*;

@RestController
@RequestMapping("/aeropuertos")
public class AeropuertoController {
    @Autowired
    private AeropuertoService aeropuertoService;

/*------------------*/
/*---Métodos POST---*/
    /*Función para insertar un Aeropuerto a la BD*/
    @PostMapping()
    public ResponseEntity<Aeropuerto> insertar(@RequestBody Aeropuerto aeropuerto){
        try {
            aeropuertoService.insertar(aeropuerto);
            return ResponseEntity.ok(aeropuerto);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

/*-----------------*/
/*---Métodos GET---*/
    /*Función para listar todos los aeropuertos que se encuentra en la BD*/
    @GetMapping()
    public List<Aeropuerto> listarTodos(){
        return aeropuertoService.listarTodos();
    }

    /*Función para lista un aeropuerto por su ID*/
    @GetMapping("/{id}")
    public ResponseEntity<Aeropuerto> listarAeropuertosXId(@PathVariable("id") int idAeropuerto){
        Optional<Aeropuerto> aeropuerto = aeropuertoService.listarXId(idAeropuerto);
        if (aeropuerto.isPresent()) {
            return ResponseEntity.ok(aeropuerto.get());  // Devuelve el aeropuerto encontrado
        } else {
            return ResponseEntity.notFound().build();  // Devuelve una respuesta 404 Not Found
        }
    }

    /*Función para listar todos los aeropuertos con su respectiva capacidad a determinada hora**/
    @GetMapping("/capacidades/{hora}")
    public List<AeropuertoDTO> listarCapacidades(@PathVariable("hora") LocalDateTime hora) {
        return aeropuertoService.obtenerCapacidadesPorHora(hora);
    }

/*-----------------*/
/*Funciones comentadas*/
//    @GetMapping("/capacidad/{idAeropuerto}")
//    public ResponseEntity<List<CapacidadAeropuertoDTO>> listarCapacidadesXId(@PathVariable("idAeropuerto") int idAeropuerto){
//        try{
//            List<CapacidadAeropuertoDTO> capacidadesAeropuertoDTO = aeropuertoService.listarCapacidadXId(idAeropuerto);
//            return  ResponseEntity.ok(capacidadesAeropuertoDTO);
//        }catch (Exception e){
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
//        }
//    }

/*-----------------*/
/*Funciones a eliminar*/
/*    @GetMapping("/hora/{horaProcesamiento}")
    public ResponseEntity<List<Aeropuerto>> listarAeropuertosxHora(@PathVariable("horaProcesamiento") LocalDateTime horaProcesamiento){
        try{
            LocalDateTime horamin = horaProcesamiento;
            System.out.println(horaProcesamiento);
            LocalDateTime horaMax = horaProcesamiento.plusHours(1);
            System.out.println(horaMax);
            List<Aeropuerto> aeropuertos = aeropuertoService.listarEntreHoras(horamin,horaMax);
            return  ResponseEntity.ok(aeropuertos);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }*/
}
