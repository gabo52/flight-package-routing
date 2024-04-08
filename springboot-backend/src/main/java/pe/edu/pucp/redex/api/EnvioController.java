package pe.edu.pucp.redex.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.service.EnvioService;

@RequestMapping("api/v1/envio")
@RestController
public class EnvioController {
    private final EnvioService envioService;

    @Autowired
    public EnvioController(EnvioService envioService) {
        this.envioService = envioService;
    }

    @PostMapping
    public void insertarEnvio(@RequestBody Envio envio){
        System.out.println("Api recibe post");
        envioService.insertarEnvio(envio);
    }
}
