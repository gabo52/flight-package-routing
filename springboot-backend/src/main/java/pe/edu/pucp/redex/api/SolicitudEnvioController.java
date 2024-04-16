package pe.edu.pucp.redex.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.model.SolicitudEnvio;
import pe.edu.pucp.redex.service.SolicitudEnvioService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RequestMapping("api/v1/solicitudEnvio")
@RestController
public class SolicitudEnvioController {
    private final SolicitudEnvioService solicitudEnvioService;

    @Autowired
    public SolicitudEnvioController(SolicitudEnvioService solicitudEnvioService) {
        this.solicitudEnvioService = solicitudEnvioService;
    }

    @PostMapping("/readTextFile")
    public List<String> insertarSolicitudEnvio(){
//        System.out.println("Api recibe post");
//        solicitudEnvioService.insertarSolicitudEnvioDAO(solicitudEnvio);
        List<String> envios = new ArrayList<>();
        try {
            File file = new File("C:/Users/User/Desktop/PUCP/2024-1/DP1/Proyecto/pruebas/pack_enviado_EBCI.txt");
            FileReader fr = new FileReader(file);
            BufferedReader br = new BufferedReader(fr);
            String line;
            while ((line = br.readLine()) != null) {
                envios.add(line);
            }
            br.close();
            fr.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return envios;

    }

    @GetMapping
    public List<SolicitudEnvio> listarSolicitudEnvioTodas(){
        return solicitudEnvioService.listarSolicitudesTodas();
    }
}
