package pe.edu.pucp.redex.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import pe.edu.pucp.redex.algorithm.HaversineCalculator;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.SolicitudEnvio;
import pe.edu.pucp.redex.service.AeropuertoService;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.service.SolicitudEnvioService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequestMapping("api/v1/solicitudEnvio")
@RestController
public class SolicitudEnvioController {
    private final SolicitudEnvioService solicitudEnvioService;
    private final EnvioService envioService;
    private final AeropuertoService aeropuertoService;

    @Autowired
    public SolicitudEnvioController(SolicitudEnvioService solicitudEnvioService, EnvioService envioService, AeropuertoService aeropuertoService) {
        this.solicitudEnvioService = solicitudEnvioService;
        this.envioService = envioService;
        this.aeropuertoService = aeropuertoService;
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
    public ArrayList<SolicitudEnvio> listarSolicitudEnvioTodas(){
        return solicitudEnvioService.listarSolicitudesTodas();
    }

    @GetMapping(path="/procesarSolicitudes")
    public int procesarSolicitudesEnvio(){
        ArrayList<SolicitudEnvio> solicitudesEnvio = solicitudEnvioService.listarSolicitudesTodas();
        for(SolicitudEnvio _solicitud: solicitudesEnvio){
            String codigoCiudadOrigen = _solicitud.getCiudadOrigen();
            String codigoCiudadDestino = _solicitud.getCiudadDestino();
            Optional<Aeropuerto> aeropuertoOri = aeropuertoService.listarAeropuertoPorCodigoCiudad(codigoCiudadOrigen);
            Optional<Aeropuerto> aeropuertoDest = aeropuertoService.listarAeropuertoPorCodigoCiudad(codigoCiudadDestino);

            HaversineCalculator haversineCalculator = new HaversineCalculator();
            double distancia = haversineCalculator.calcularDistanciaHaversine(
                    aeropuertoOri.orElseThrow().getLatitud(),
                    aeropuertoOri.orElseThrow().getLongitud(),
                    aeropuertoDest.orElseThrow().getLatitud(),
                    aeropuertoDest.orElseThrow().getLongitud()
            );
            System.out.println("La distancia desde el aeropuerto " + aeropuertoOri.orElseThrow().getNombre() +
                    "y el aeropuerto " + aeropuertoDest.orElseThrow().getNombre() + "es: " + distancia + "km");
        }
        return 1;
    }
}
