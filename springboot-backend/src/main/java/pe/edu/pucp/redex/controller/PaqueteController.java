package pe.edu.pucp.redex.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.pucp.redex.dto.PaqueteDTO;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.service.PaqueteService;

import java.util.ArrayList;
import java.util.List;
@RequestMapping("/paquetes")
@RestController
public class PaqueteController {
    @Autowired
    PaqueteService paqueteService;

    @GetMapping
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
}
