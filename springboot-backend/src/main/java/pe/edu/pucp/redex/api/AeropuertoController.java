package pe.edu.pucp.redex.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.service.AeropuertoService;
import pe.edu.pucp.redex.service.EnvioService;

import java.util.ArrayList;

@RequestMapping("api/v1/aeropuerto")
@RestController
public class AeropuertoController {
    private final AeropuertoService aeropuertoService;

    @Autowired
    public AeropuertoController(AeropuertoService aeropuertoService) {
        this.aeropuertoService = aeropuertoService;
    }

    @PostMapping
    public void insertarAeropuertos(@RequestBody ArrayList<Aeropuerto> aeropuertos){
        aeropuertoService.insertarAeropuertos(aeropuertos);
    }

    @GetMapping
    public ArrayList<Aeropuerto> listarAeropuertosTodos(){
        return aeropuertoService.listarAeropuertosTodos();
    }

    @GetMapping(path="{codigoCiudad}")
    public Aeropuerto listarAeropuertoPorCodigoCiudad(@PathVariable("codigoCiudad") String codigoCiudad){
        return aeropuertoService.listarAeropuertoPorCodigoCiudad(codigoCiudad).
                orElse(null);
    }
}
