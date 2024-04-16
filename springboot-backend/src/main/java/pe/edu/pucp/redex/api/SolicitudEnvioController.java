package pe.edu.pucp.redex.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.model.SolicitudEnvio;
import pe.edu.pucp.redex.service.SolicitudEnvioService;

import java.util.List;

@RequestMapping("api/v1/solicitudEnvio")
@RestController
public class SolicitudEnvioController {
    private final SolicitudEnvioService solicitudEnvioService;

    @Autowired
    public SolicitudEnvioController(SolicitudEnvioService solicitudEnvioService) {
        this.solicitudEnvioService = solicitudEnvioService;
    }

    @PostMapping
    public void insertarSolicitudEnvio(@RequestBody SolicitudEnvio solicitudEnvio){
        System.out.println("Api recibe post");
        solicitudEnvioService.insertarSolicitudEnvioDAO(solicitudEnvio);
    }

    @GetMapping
    public List<SolicitudEnvio> listarSolicitudEnvioTodas(){
        return solicitudEnvioService.listarSolicitudesTodas();
    }
}
