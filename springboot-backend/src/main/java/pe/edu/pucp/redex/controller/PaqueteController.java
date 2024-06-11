package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.dto.Paquetes.PaqueteDTO;
import pe.edu.pucp.redex.dto.Vuelos.VueloRutaDTO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.service.AeropuertoService;
import pe.edu.pucp.redex.service.PaqueteService;

import java.util.ArrayList;
import java.util.List;
@RequestMapping("/paquetes")
@RestController
public class PaqueteController {
    @Autowired
    PaqueteService paqueteService;
    @Autowired
    AeropuertoService aeropuertoService;

/*-----------------*/
/*---Método GET---*/
    @GetMapping("/planificados")
    public ResponseEntity<List<PaqueteDTO>> listarPlanificados(){
        try {
            List<Paquete> paquetes = paqueteService.listarPlanificados();
            List<PaqueteDTO> paquetesDTOS = new ArrayList<>();
            for(Paquete paquete: paquetes){
                PaqueteDTO paqueteDTO = new PaqueteDTO(paquete.getIdPaquete(),
                        paquete.getNumeroTracking(),paquete.getAeropuertoOrigen().getNombre(),
                        paquete.getAeropuertoDestino().getNombre(),paquete.getNumeroTracking(),
                        paquete.getHoraCreacion(),paquete.getEnvio().getIdEnvio());
                paquetesDTOS.add(paqueteDTO);
            }
            return ResponseEntity.ok(paquetesDTOS);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/ruta/{id}")
    public ResponseEntity<List<VueloRutaDTO>> listarRuta(@PathVariable("id") int idPaquete){
        try {
            Paquete paquete = paqueteService.listarXId(idPaquete);
            List<Aeropuerto> aeropuertos= aeropuertoService.listarTodos();
            List<VueloRutaDTO> vuelosPaquete = new ArrayList<>();
            if(paquete != null){
                Envio envioPaquete = paquete.getEnvio();

                for(Vuelo vuelo:paquete.getVuelos()){
                    Aeropuerto aeropuertoOrigen = aeropuertos.get(vuelo.getOrigen()-1);
                    Aeropuerto aeropuertoDestino = aeropuertos.get(vuelo.getDestino()-1);
                    VueloRutaDTO vueloPaquete = new VueloRutaDTO(vuelo.getIdVuelo(),aeropuertoOrigen.getNombre(),
                            aeropuertoOrigen.getPais(),aeropuertoOrigen.getCodigo(),aeropuertoOrigen.getLatitud(),
                            aeropuertoOrigen.getLongitud(), aeropuertoDestino.getNombre(), aeropuertoDestino.getPais(),
                            aeropuertoDestino.getCodigo(),aeropuertoDestino.getLatitud(), aeropuertoDestino.getLongitud(),
                            vuelo.getHoraSalida(), vuelo.getHoraLlegada(),
                            vuelo.getOrigen(), vuelo.getDestino(), vuelo.getCapacidadTotal(),vuelo.getCapacidadDisponible());
                    vuelosPaquete.add(vueloPaquete);
                }
            }
            return ResponseEntity.ok(vuelosPaquete);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
