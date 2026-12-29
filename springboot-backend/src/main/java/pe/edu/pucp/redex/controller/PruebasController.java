package pe.edu.pucp.redex.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.pucp.redex.algorithm.Planificador;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.MotivoRechazo;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.service.AeropuertoService;
import pe.edu.pucp.redex.service.CargaDatosService;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.service.VueloService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/pruebas")
public class PruebasController {

    @Autowired
    CargaDatosService cargaDatosService;

    @Autowired
    AeropuertoService aeropuertoService;
    @Autowired
    private Planificador planificador;

    @Autowired
    EnvioService envioService;
    @Autowired
    VueloService vueloService;

    @PostMapping("/cargarDatosColapso")
    public ResponseEntity<String> cargarDatos(@RequestParam("file") MultipartFile file){
        try{
            // Leer el archivo línea por línea
            LocalDate diaInicio = LocalDate.of(2024,6,16);
            cargaDatosService.recargarConEnvios(diaInicio, 10, file.getInputStream());
            return ResponseEntity.ok("Envios guardados en BD");
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



    /*Planifica los envíos pendientes, hora a hora, hasta el primer rechazado o hasta que no quede ninguno*/
    @PostMapping("/simularColapso")
    public ResponseEntity<String> simulacion(){

        try{
            int numEnvios = 0;
            Optional<Envio> siguiente = envioService.buscarSiguientePendiente();

            while(siguiente.isPresent()){
                LocalDateTime horaFin = siguiente.get().getHoraRealSalidaOrigen().truncatedTo(ChronoUnit.HOURS).plusHours(1);
                List<Envio> envios = envioService.listarHastaFechaSinProcesar(horaFin);

                List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
                SistemaVuelos sistemaVuelosSimulacion = new SistemaVuelos();
                sistemaVuelosSimulacion.cargarAeropuertosDesdeBD(aeropuertos);
                LocalDateTime horaInicio = envios.get(0).getHoraRealSalidaOrigen();
                sistemaVuelosSimulacion.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaInicio,horaFin.plusDays(3)));

                List<Envio> procesados = new ArrayList<>();
                Envio envioRechazado = null;

                for(Envio envioAProcesar: envios){

                    List<Paquete> paquetesProcesados = new ArrayList<>();

                    for (int j = 0; j < envioAProcesar.getNumeroPaquetes(); j++) {
                        Paquete paquete = new Paquete(); // Crear un nuevo paquete basado en los atributos de envío
                        paquete.cargarDatosDesdeEnvio(envioAProcesar,j+1);


                        // Asociar el paquete al envío
                        paquete.setEnvio(envioAProcesar);

                        // Añadir el paquete a la lista de paquetes procesados
                        paquetesProcesados.add(paquete);
                    }

                    // Asignar la lista de paquetes al envío
                    envioAProcesar.setPaquetes(paquetesProcesados);

                    planificador.procesarEnvio(envioAProcesar,sistemaVuelosSimulacion);
                    procesados.add(envioAProcesar);

                    if("Rechazado".equals(envioAProcesar.getEstado())){
                        envioRechazado = envioAProcesar;
                        break;
                    }
                    numEnvios++;
                }

                envioService.procesarEnvios(procesados);
                if(envioRechazado != null){
                    if(envioRechazado.getMotivoRechazo() == MotivoRechazo.SIN_VUELOS){
                        return ResponseEntity.ok("Simulacion detenida, sin colapso: no hay vuelos cargados que lleguen a tiempo para el envio del "
                                + envioRechazado.getHoraRealSalidaOrigen() + ". Envios planificados: " + numEnvios);
                    }
                    return ResponseEntity.ok("Simulacion caida el: " + envioRechazado.getHoraRealSalidaOrigen()
                            + ". Envios planificados: " + numEnvios);
                }
                System.out.println("Todos los envios fueron procesados hasta "+horaFin);
                siguiente = envioService.buscarSiguientePendiente();
            }

            return ResponseEntity.ok("Simulacion terminada sin colapso. Envios planificados: " + numEnvios);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
