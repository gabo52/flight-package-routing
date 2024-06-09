package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.service.PaqueteService;

import java.util.List;
@RequestMapping("/paquetes")
@RestController
public class PaqueteController {
    @Autowired
    PaqueteService paqueteService;

    @GetMapping
    public List<Paquete> listarPlanificados(){
        return paqueteService.listarPlanificados();
    }
}
