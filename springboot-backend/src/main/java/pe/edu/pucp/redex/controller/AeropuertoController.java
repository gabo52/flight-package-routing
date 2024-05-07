package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.service.AeropuertoService;

import java.util.List;

@RestController
@RequestMapping("/aeropuerto")
public class AeropuertoController {
    @Autowired
    private AeropuertoService aeropuertoService;

//    @PostMapping("/add")
//    public ResponseEntity<String> add(@RequestBody Aeropuerto aeropuerto){
//        try {
//            aeropuertoService.insertarAeropuertos();
//            return ResponseEntity.ok("Se han agregado los aeropuertos");
//        }
//    }

    @GetMapping("/listarTodos")
    public List<Aeropuerto> listarAeropuertosTodos(){
        return aeropuertoService.listarAeropuertosTodos();
    }
}
