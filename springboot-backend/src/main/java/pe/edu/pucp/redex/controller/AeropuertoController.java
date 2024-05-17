package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.service.AeropuertoService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/aeropuertos")
public class AeropuertoController {
    @Autowired
    private AeropuertoService aeropuertoService;

    @PostMapping()
    public ResponseEntity<Aeropuerto> add(@RequestBody Aeropuerto aeropuerto){
        try {
            aeropuertoService.insertarAeropuerto(aeropuerto);
            return ResponseEntity.ok(aeropuerto);
        }catch (Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping()
    public List<Aeropuerto> listarAeropuertosTodos(){
        return aeropuertoService.listarAeropuertosTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aeropuerto> listarAeropuertosXId(@PathVariable("id") int idAeropuerto){
        Optional<Aeropuerto> aeropuerto = aeropuertoService.listarXId(idAeropuerto);
        if (aeropuerto.isPresent()) {
            return ResponseEntity.ok(aeropuerto.get());  // Devuelve el aeropuerto encontrado
        } else {
            return ResponseEntity.notFound().build();  // Devuelve una respuesta 404 Not Found
        }
    }
}
