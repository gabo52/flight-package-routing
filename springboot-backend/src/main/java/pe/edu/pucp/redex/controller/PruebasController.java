package pe.edu.pucp.redex.controller;

import java.io.IOException;
import java.io.InputStream;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.pucp.redex.algorithm.aco.ACO;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.model.SubRuta;
import pe.edu.pucp.redex.service.AeropuertoService;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.service.VueloService;
import pe.edu.pucp.redex.utils.LectorArchivos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/pruebas")
public class PruebasController {

    private final SistemaVuelos sistemaVuelos;

    @Autowired
    AeropuertoService aeropuertoService;

    @Autowired
    EnvioService envioService;
    @Autowired
    VueloService vueloService;

    public PruebasController(SistemaVuelos sistemaVuelos) {
        this.sistemaVuelos = sistemaVuelos;
    }

    @PostMapping("/cargarDatosColapso")
    public ResponseEntity<String> cargarDatos(@RequestParam("file") MultipartFile file){
        try{
            // Leer el archivo línea por línea
            LocalDate diaInicio = LocalDate.of(2024,1,31);
            cargarVuelosEnvios(diaInicio,file);
            return ResponseEntity.ok("Envios guardados en BD");
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }



    @PostMapping("/simularColapso")
    public ResponseEntity<String> simulacion(){

        try{

            LocalDateTime horaInicioSimulacion =
                    LocalDateTime.of(2024,1,31,0,0,0);
            LocalDateTime horaFin = horaInicioSimulacion.plusHours(1);
            System.out.println("Simulacion iniciada el: " + horaFin);
            boolean simulacionColapsada = false;
            int numEnvios = 0;
            // Leer el archivo línea por línea
            while(!simulacionColapsada){

                List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
                SistemaVuelos sistemaVuelosSimulacion = new SistemaVuelos();
                sistemaVuelosSimulacion.cargarAeropuertosDesdeBD(aeropuertos);
                List<Envio> envios = envioService.listarHastaFechaSinProcesar(horaFin);

                if(envios==null || envios.isEmpty()){
                    horaFin = horaFin.plusHours(1);
                    continue;
                }

                LocalDateTime horaInicio = envios.get(0).getHoraRealSalidaOrigen();
                sistemaVuelosSimulacion.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaInicio,horaFin.plusDays(3)));


                int lastId = envioService.obtenerUltimoId();
                boolean rechazado = false;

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

                    if(rechazado){
                        envioAProcesar.setEstado("Rechazado");
                        for(Paquete paquete: envioAProcesar.getPaquetes()){
                            paquete.setEstado("Rechazado");
                        }
                    }

                    ACO.procesarEnvio(envioAProcesar,sistemaVuelosSimulacion);
                    if(envioAProcesar.getEstado()=="Rechazado"){
                        //rechazado = true;
                        //simulacionColapsada = true;
                        for(Paquete paquete: envioAProcesar.getPaquetes()){
                            paquete.setEstado("Rechazado");
                        }
                        System.out.println(envioAProcesar);
                        continue;
                    }else{
                        numEnvios++;
                        System.out.println("Envio nro " + numEnvios + " procesado");
                    }

                    Hashids hashids = new Hashids("un_salt_", 8);
                    String code = hashids.encode(lastId);
                    envioAProcesar.setNumeroTracking(code);

                    if (Objects.equals(envioAProcesar.getCodigo(), "") || envioAProcesar.getCodigo() == null) {
                        envioAProcesar.setCodigo(String.valueOf(lastId + 1));
                    }

                    if(envioAProcesar.getEstado()=="Planificado"){
                        for(Paquete paqueteProcesado: envioAProcesar.getPaquetes()){
                            paqueteProcesado.setEstado("Planificado");
                            paqueteProcesado.setNumeroTracking(envioAProcesar.getNumeroTracking());
                            paqueteProcesado.setHoraRealLlegadaDestino(envioAProcesar.getHoraRealLlegadaDestino());
                        }
                    }

                    lastId++;

                    if(simulacionColapsada){
                        break;
                    }
                }

                envioService.procesarEnvios(envios);
                if(!simulacionColapsada){
                    System.out.println("Todos los envios fueron procesados hasta "+horaFin);
                }
                horaFin = horaFin.plusHours(1);
            }

            System.out.println("Simulacion caida el: "+ horaFin);
            System.out.println("Se procesaron "+ numEnvios);
            return  ResponseEntity.ok("Simulacion caida el: "+ horaFin);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private void cargarVuelosEnvios(LocalDate diaInicio,MultipartFile file){
        InputStream inputStream = null;
        try{
            String pathAeropuertos = "src/main/java/pe/edu/pucp/redex/data/Aeropuerto.husos.v3.completo.txt";
            String pathVuelos = "src/main/java/pe/edu/pucp/redex/data/planes_vuelo.v4.txt";
            inputStream = file.getInputStream();
            //Borramos los vuelos existentes
            vueloService.eliminarTodosBD();
            envioService.eliminarTodos();
            sistemaVuelos.cargarDatosBD(pathAeropuertos,pathVuelos,diaInicio,10*31);
            System.out.println("Vuelos y aeropuertos cargados correctamente");

            List<Envio> enviosNoProcesados = LectorArchivos.LeerEnviosMultipartfile(file,sistemaVuelos.getAeropuertos());
            envioService.procesarEnviosSimulacion(enviosNoProcesados);
            System.out.println("Envios cargados correctamente");
        }catch (Exception e) {
            e.printStackTrace();
        }finally {
            if(inputStream != null){
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
