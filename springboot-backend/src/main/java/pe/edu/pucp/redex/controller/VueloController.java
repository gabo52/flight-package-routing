package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.dto.Vuelos.VueloDTO;
import pe.edu.pucp.redex.service.VueloService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/vuelos")
public class VueloController {
    @Autowired
    private VueloService vueloService;

/*-----------------*/
/*---Método POST---*/
    /*Función para insertar en BD un Vuelo*/
    @PostMapping()
    public ResponseEntity<Vuelo> insertarVuelo(@RequestBody Vuelo vuelo){
        try{
            vueloService.insertar(vuelo);
            return ResponseEntity.ok(vuelo);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

/*-----------------*/
/*---Método GET---*/
    /*Función para listar todos los vuelos que están en la BD*/
    @GetMapping()
    public ResponseEntity<List<Vuelo>> listarVuelosTodos(){
        try {
            List<Vuelo> vuelos = vueloService.listarVuelosTodos();
            return ResponseEntity.ok(vuelos);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la lista de vuelos", e);
        }
    }

    /*Función para listar un vuelo por ID*/
    @GetMapping("/{id}")
    public ResponseEntity<Vuelo>  listarVueloXId(@PathVariable("id") int id){
        Optional<Vuelo> resultado = vueloService.listarXId(id);
        return resultado
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /*Función para listar todos los vuelos de acuerdo a una estructura*/
    @GetMapping("/listarVuelosDTO")
    public ResponseEntity<List<VueloDTO>> listarVuelosDTOTodos(){
        try {
            List<VueloDTO> vuelos = vueloService.listarVuelosDTO();
            return ResponseEntity.ok(vuelos);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la lista de vuelos", e);
        }
    }


    @GetMapping("/listarVuelosEntreFechas/{inicio}/{fin}")
    public ResponseEntity<List<Vuelo>>  listarVuelosEntreFechas(@PathVariable("inicio")LocalDateTime horaInicio,
                                                          @PathVariable("fin") LocalDateTime horaFin){
        try {
            List<Vuelo> vuelos = vueloService.listarVuelosEntreFechas2(horaInicio,horaFin);
            return ResponseEntity.ok(vuelos);
        }catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la lista de vuelos", e);
        }
    }

}
