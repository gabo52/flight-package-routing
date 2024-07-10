package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoDTO;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoDTOV2;
import pe.edu.pucp.redex.dto.Envios.ListaEnviosDTO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.service.AeropuertoService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/aeropuertos")
public class AeropuertoController {
    @Autowired
    private AeropuertoService aeropuertoService;

/*------------------*/
/*---Método POST---*/
    /*Función para insertar un Aeropuerto a la BD*/
    @PostMapping()
    public ResponseEntity<Aeropuerto> insertar(@RequestBody Aeropuerto aeropuerto){
        try {
            Aeropuerto aeropuertoCreado = aeropuertoService.insertar(aeropuerto);
            System.out.println("Se creo el aeropuerto con id "+ aeropuertoCreado.getIdAeropuerto());
            return ResponseEntity.ok(aeropuertoCreado);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

/*-----------------*/
/*---Método GET---*/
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

    /*Función para listar todos los aeropuertos con su respectiva capacidad a determinada hora**/
    @GetMapping("/capacidadesV2/{hora}")
    public List<AeropuertoDTOV2> listarCapacidadesV2(@PathVariable("hora") LocalDateTime hora) {
        return aeropuertoService.obtenerCapacidadesPorHoraV2(hora);
    }

    @GetMapping("/capacidadesPag/{hora}")
    public ResponseEntity<List<AeropuertoDTO>> listarCapacidades(
            @PathVariable("hora") LocalDateTime hora,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AeropuertoDTO> aeropuertosPage = aeropuertoService.obtenerCapacidadesPorHoraPag(hora, pageable);
        return ResponseEntity.ok(aeropuertosPage.getContent());
    }

    @GetMapping("/capacidadesPagV2/{hora}")
    public ResponseEntity<Page<AeropuertoDTO>> capacidadesPagV2(
            @PathVariable("hora") LocalDateTime hora,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AeropuertoDTO> aeropuertosPage = aeropuertoService.obtenerCapacidadesPorHoraPag(hora, pageable);
        return ResponseEntity.ok(aeropuertosPage);
    }

    /*Funcion para eliminar un aeropuerto por su id*/
    @DeleteMapping("/{id}")
    public ResponseEntity<String> eliminarAeropuerto(@PathVariable("id") int idAeropuerto){
        try {
            String mensajeEliminacion = aeropuertoService.borrarXId(idAeropuerto);
            System.out.println(mensajeEliminacion);
            return ResponseEntity.ok(mensajeEliminacion);
        }catch (Exception e){
            return ResponseEntity.notFound().build();
        }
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
