package pe.edu.pucp.redex.controller;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.pucp.redex.algorithm.aco.ACO;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.dto.Envios.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.Envios.TrayectoriasEnviosDTO;
import pe.edu.pucp.redex.dto.Utils.LocalDateTimeDTO;
import pe.edu.pucp.redex.dto.Vuelos.VueloRutaDTO;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoNombreCodigoDTO;
import pe.edu.pucp.redex.dto.Envios.EnvioVueloEstadoDTO;
import pe.edu.pucp.redex.dto.Envios.ListaEnviosDTO;
import pe.edu.pucp.redex.dto.Vuelos.VueloEstadoDTO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.service.AeropuertoService;
import pe.edu.pucp.redex.service.EnvioService;
import pe.edu.pucp.redex.service.VueloService;
import pe.edu.pucp.redex.utils.LectorArchivos;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.utils.ReportePDF;

import java.net.MalformedURLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/envios")
public class EnvioController {
    @Autowired
    private EnvioService envioService;
    @Autowired
    private AeropuertoService aeropuertoService;
    @Autowired
    private VueloService vueloService;

    /*-----------------*/
    /*---Método POST---*/
    /*Función para guardar en BD los envios cargados desde un solo archivo*/
    /*Nota: Los envios son guardados con el estado No Procesado*/
    /*Nota: ¿Se usará?*/
    /*Se esta usando para probar, usar la misma logica para recibir varios archivos*/
    @PostMapping("/cargarEnviosTxt")
    public ResponseEntity<String> simulacion(@RequestParam("file") MultipartFile file){
        try{
            // Leer el archivo línea por línea
            List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
            List<Envio> enviosNoProcesados = LectorArchivos.LeerEnviosMultipartfile(file,aeropuertos);
            enviosNoProcesados = envioService.procesarEnviosSimulacion(enviosNoProcesados);
            return ResponseEntity.ok("Envios guardados en BD");
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /*Función para guardar en BD los envios cargados desde varios archivos*/
    /*Nota: Los envios son guardados con el estado No Procesado*/
    @PostMapping("/cargarVariosArchivosEnvios")
    public ResponseEntity<String> cargarVariosArchivosEnvios(@RequestBody List<MultipartFile> files) {
        try {
            // Leer cada archivo y procesarlos
            for (MultipartFile file : files) {
                System.out.println("Procesando archivo: " + file.getOriginalFilename());
                List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
                List<Envio> enviosNoProcesados = LectorArchivos.LeerEnviosMultipartfile(file, aeropuertos);
                enviosNoProcesados = envioService.procesarEnviosSimulacion(enviosNoProcesados);
            }
            return ResponseEntity.ok("Envíos guardados en BD");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /*Función para guardar en BD los envios cargados desde varios archivos*/
    /*Nota: Los envios son guardados con el estado  Procesado*/
    /*Nota: Es para operaciones diarias*/

    @PostMapping("/cargarVariosArchivosYProcesar")
    public ResponseEntity<List<Envio>> cargarVariosArchivosYProcesar(
            @RequestParam("hini") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hini,
            @RequestParam("files") List<MultipartFile> files) {
        try {
            System.out.println("Comenzando a procesar archivos");
            List<Envio> enviosNoProcesados = new ArrayList<>();
            // Leer cada archivo y procesarlos
            for (MultipartFile file : files) {
                List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
                List<Envio> enviosFromFile  = LectorArchivos.LeerEnviosMultipartfile(file, aeropuertos);
                for(Envio _envio: enviosFromFile){
                    LocalDateTime horaCreacion = LocalDateTime.of(hini.getYear(),hini.getMonth(),hini.getDayOfMonth(),
                            hini.getHour(),hini.getMinute(),hini.getSecond());
                    _envio.setHoraCreacion(horaCreacion);
                }
                enviosNoProcesados.addAll(enviosFromFile);
            }

            // Leer el archivo línea por línea
            List<Aeropuerto> aeropuertosBD = aeropuertoService.listarTodos();
            SistemaVuelos sistemaVuelos = new SistemaVuelos();
            sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertosBD);
            if(enviosNoProcesados==null || enviosNoProcesados.isEmpty()){
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }

            envioService.procesarEnvios(enviosNoProcesados);

            // Ordenar enviosNoProcesados por horaRealSalidaOrigen
            Collections.sort(enviosNoProcesados, new Comparator<Envio>() {
                @Override
                public int compare(Envio e1, Envio e2) {
                    return e1.getHoraRealSalidaOrigen().compareTo(e2.getHoraRealSalidaOrigen());
                }
            });

            LocalDateTime horaInicio = enviosNoProcesados.get(0).getHoraRealSalidaOrigen();
            sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaInicio,horaInicio.plusDays(3)));


            int lastId = envioService.obtenerUltimoId();
            boolean rechazado = false;

            for(Envio envioAProcesar: enviosNoProcesados){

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

                ACO.procesarEnvio(envioAProcesar,sistemaVuelos);
                if(envioAProcesar.getEstado()=="Rechazado"){
                    rechazado = true;
                    for(Paquete paquete: envioAProcesar.getPaquetes()){
                        paquete.setEstado("Rechazado");
                    }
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
            }

            envioService.procesarEnvios(enviosNoProcesados);
            System.out.println("Terminar de procesar archivos");
            return ResponseEntity.ok(enviosNoProcesados);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /*Función para procesar un envío con un paquete o varios paquetes con el ACO */
    @PostMapping("/procesarxPaquetes")
    public ResponseEntity<Envio> procesarxPaquetes(@RequestBody Envio envio){
        try {
            SistemaVuelos sistemaVuelos = new SistemaVuelos();
            sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertoService.listarTodos());
            LocalDateTime horaMaxLlegada = envio.calcularMaxHoraLlegada(sistemaVuelos);
            LocalDateTime horaSalida = envio.getHoraRealSalidaOrigen();


            sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaSalida, horaMaxLlegada));
            List<Paquete> paquetesProcesados = new ArrayList<>();

            for (int i = 0; i < envio.getNumeroPaquetes(); i++) {
                Paquete paquete = new Paquete(); // Crear un nuevo paquete basado en los atributos de envío
                paquete.cargarDatosDesdeEnvio(envio,i+1);
                // Asociar el paquete al envío
                paquete.setEnvio(envio);
                // Añadir el paquete a la lista de paquetes procesados
                paquetesProcesados.add(paquete);
            }
            // Asignar la lista de paquetes al envío
            envio.setPaquetes(paquetesProcesados);
            // Procesar el envío
            Envio envioProcesado = ACO.procesarEnvio(envio, sistemaVuelos);

            int lastId = envioService.obtenerUltimoId();
            Hashids hashids = new Hashids("un_salt_", 8);
            String code = hashids.encode(lastId);
            envioProcesado.setNumeroTracking(code);
            envioProcesado.setCodigo(String.valueOf(lastId + 1));

            for(Paquete paquete: envioProcesado.getPaquetes()){
                paquete.setNumeroTracking(code);
            }
            // Guardar el envío y los paquetes en la base de datos
            envioProcesado = envioService.procesarEnvio(envioProcesado);
            return ResponseEntity.ok(envioProcesado);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /*Función que se utiliza para procesar los pedidos en la planificación por batches*/
    /*Nota: Esta función si considera los paquetes*/
    @PostMapping("/procesarHastaHora")
    public ResponseEntity<Void> procesarPorHora(@RequestBody LocalDateTimeDTO horaFinDTO) {
        LocalDateTime horaFin = horaFinDTO.getHoraFin();
        try {
            // Medir tiempo de inicio
            long startTime = System.currentTimeMillis();
            System.out.println("Inicia procesamiento: " + horaFin);
            // Leer el archivo línea por línea
            List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
            SistemaVuelos sistemaVuelos = new SistemaVuelos();
            sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertos);
            List<Envio> envios = envioService.listarHastaFechaSinProcesar(horaFin);
            System.out.println("Cantidad de envios a procesar: " + envios.size());
            if (envios == null || envios.isEmpty()) {
                System.out.println("Finaliza: " + horaFin);
                // Medir tiempo de fin
                long endTime = System.currentTimeMillis();
                // Calcular duración en milisegundos
                long duration = endTime - startTime;
                // Imprimir duración en consola o hacer lo que desees con ella
                System.out.println("Tiempo transcurrido: " + duration + " milisegundos");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            LocalDateTime horaInicio = envios.get(0).getHoraRealSalidaOrigen();
            sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaInicio, horaFin.plusDays(3)));

            int lastId = envioService.obtenerUltimoId();
            boolean rechazado = false;

            for (Envio envioAProcesar : envios) {

                List<Paquete> paquetesProcesados = new ArrayList<>();

                for (int j = 0; j < envioAProcesar.getNumeroPaquetes(); j++) {
                    Paquete paquete = new Paquete(); // Crear un nuevo paquete basado en los atributos de envío
                    paquete.cargarDatosDesdeEnvio(envioAProcesar, j + 1);

                    // Asociar el paquete al envío
                    paquete.setEnvio(envioAProcesar);

                    // Añadir el paquete a la lista de paquetes procesados
                    paquetesProcesados.add(paquete);
                }

                // Asignar la lista de paquetes al envío
                envioAProcesar.setPaquetes(paquetesProcesados);

                if (rechazado) {
                    envioAProcesar.setEstado("Rechazado");
                    for (Paquete paquete : envioAProcesar.getPaquetes()) {
                        paquete.setEstado("Rechazado");
                    }
                }

                // Llamar al método que quieres medir
                ACO.procesarEnvio(envioAProcesar, sistemaVuelos);

                if ("Rechazado".equals(envioAProcesar.getEstado())) {
                    System.out.println("Rechazado");
                    rechazado = true;
                    for (Paquete paquete : envioAProcesar.getPaquetes()) {
                        paquete.setEstado("Rechazado");
                    }
                }

                Hashids hashids = new Hashids("un_salt_", 8);
                String code = hashids.encode(lastId);
                envioAProcesar.setNumeroTracking(code);

                if (Objects.equals(envioAProcesar.getCodigo(), "") || envioAProcesar.getCodigo() == null) {
                    envioAProcesar.setCodigo(String.valueOf(lastId + 1));
                }

                if ("Planificado".equals(envioAProcesar.getEstado())) {
                    for (Paquete paqueteProcesado : envioAProcesar.getPaquetes()) {
                        paqueteProcesado.setEstado("Planificado");
                        paqueteProcesado.setNumeroTracking(envioAProcesar.getNumeroTracking());
                        paqueteProcesado.setHoraRealLlegadaDestino(envioAProcesar.getHoraRealLlegadaDestino());
                    }
                }

                lastId++;
            }

            envioService.procesarEnvios(envios);

            System.out.println("Finaliza: " + horaFin);
            // Medir tiempo de fin
            long endTime = System.currentTimeMillis();
            // Calcular duración en milisegundos
            long duration = endTime - startTime;
            // Imprimir duración en consola o hacer lo que desees con ella
            System.out.println("Tiempo transcurrido: " + duration + " milisegundos");
            return ResponseEntity.ok().build();
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Hubo un error de índice \nEs muy probable que no se hayan encontrado envíos en estado pendiente" +
                    "\nFecha máxima consultada: " + horaFin);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /*Función que se utiliza para procesar los pedidos en la planificación por batches*/
    /*Nota: Esta función si considera los paquetes*/
    @PostMapping("/procesarDesdeHoraV2")
    public ResponseEntity<Void> procesarDesdeHoraV2(
            @RequestParam("horaIni") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime horaIni,
            @RequestParam("horaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime horaFin) {
        try {
            // Medir tiempo de inicio
            long startTime = System.currentTimeMillis();
            System.out.println("Inicia procesamiento desde: " + horaIni + " hasta: " + horaFin);
            // Leer el archivo línea por línea
            List<Aeropuerto> aeropuertos = aeropuertoService.listarTodos();
            SistemaVuelos sistemaVuelos = new SistemaVuelos();
            sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertos);
            List<Envio> envios = envioService.listarDesdeHastaFechaSinProcesar(horaIni, horaFin);
            System.out.println("Cantidad de envios a procesar: " + envios.size());
            if (envios == null || envios.isEmpty()) {
                System.out.println("Finaliza: " + horaFin);
                // Medir tiempo de fin
                long endTime = System.currentTimeMillis();
                // Calcular duración en milisegundos
                long duration = endTime - startTime;
                // Imprimir duración en consola o hacer lo que desees con ella
                System.out.println("Tiempo transcurrido: " + duration + " milisegundos");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            LocalDateTime horaInicio = envios.get(0).getHoraRealSalidaOrigen();
            sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaInicio, horaFin.plusDays(3)));

            int lastId = envioService.obtenerUltimoId();
            boolean rechazado = false;

            for (Envio envioAProcesar : envios) {

                List<Paquete> paquetesProcesados = new ArrayList<>();

                for (int j = 0; j < envioAProcesar.getNumeroPaquetes(); j++) {
                    Paquete paquete = new Paquete(); // Crear un nuevo paquete basado en los atributos de envío
                    paquete.cargarDatosDesdeEnvio(envioAProcesar, j + 1);

                    // Asociar el paquete al envío
                    paquete.setEnvio(envioAProcesar);

                    // Añadir el paquete a la lista de paquetes procesados
                    paquetesProcesados.add(paquete);
                }

                // Asignar la lista de paquetes al envío
                envioAProcesar.setPaquetes(paquetesProcesados);

                if (rechazado) {
                    envioAProcesar.setEstado("Rechazado");
                    for (Paquete paquete : envioAProcesar.getPaquetes()) {
                        paquete.setEstado("Rechazado");
                    }
                }

                // Llamar al método que quieres medir
                ACO.procesarEnvio(envioAProcesar, sistemaVuelos);

                if ("Rechazado".equals(envioAProcesar.getEstado())) {
                    System.out.println("Rechazado");
                    rechazado = true;
                    for (Paquete paquete : envioAProcesar.getPaquetes()) {
                        paquete.setEstado("Rechazado");
                    }
                }

                Hashids hashids = new Hashids("un_salt_", 8);
                String code = hashids.encode(lastId);
                envioAProcesar.setNumeroTracking(code);

                if (Objects.equals(envioAProcesar.getCodigo(), "") || envioAProcesar.getCodigo() == null) {
                    envioAProcesar.setCodigo(String.valueOf(lastId + 1));
                }

                if ("Planificado".equals(envioAProcesar.getEstado())) {
                    for (Paquete paqueteProcesado : envioAProcesar.getPaquetes()) {
                        paqueteProcesado.setEstado("Planificado");
                        paqueteProcesado.setNumeroTracking(envioAProcesar.getNumeroTracking());
                        paqueteProcesado.setHoraRealLlegadaDestino(envioAProcesar.getHoraRealLlegadaDestino());
                    }
                }

                lastId++;
            }

            envioService.procesarEnvios(envios);

            System.out.println("Finaliza: " + horaFin);
            // Medir tiempo de fin
            long endTime = System.currentTimeMillis();
            // Calcular duración en milisegundos
            long duration = endTime - startTime;
            // Imprimir duración en consola o hacer lo que desees con ella
            System.out.println("Tiempo transcurrido: " + duration + " milisegundos");
            return ResponseEntity.ok().build();
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Hubo un error de índice \nEs muy probable que no se hayan encontrado envíos en estado pendiente" +
                    "\nFecha máxima consultada: " + horaFin);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /*-----------------*/
    /*---Método GET---*/
    /*Funcion que lista todos los envios en la BD*/
    @GetMapping()
    public ResponseEntity<List<Envio>> listarEnviosTodos(){
        try {
            List<Envio> envios = envioService.listarEnviosTodos();
            return ResponseEntity.ok(envios);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la lista de envíos", e);
        }
    }

    /*Funcion que lista un envio por su ID*/
    @GetMapping("/{id}")
    public ResponseEntity<Envio>  listarEnvioXId(@PathVariable("id") int id){
        Optional<Envio> resultado = envioService.listarXId(id);
        return resultado
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /*Funcion que lista un envio por su ID y el estado de los vuelos del envio dependiendo de la hora que nos pasan */
    @GetMapping("/{id}/{fechaHora}")
    public EnvioVueloEstadoDTO listarEnvioXId(@PathVariable("id") int id, @PathVariable("fechaHora") LocalDateTime fechaHora){
        EnvioVueloEstadoDTO envioDTO = new EnvioVueloEstadoDTO();
        Optional<Envio> resultado = envioService.listarXId(id);
        Envio envio = resultado.get();
        envio.getVuelos().forEach(vuelo -> vuelo.determinarEstado(fechaHora));
        return convertToDTOEnvioVuelo(envio);
    }

    @GetMapping("/fechas/{fechaIni}/{fechaFin}")
    public ResponseEntity<List<Envio>> listarEntreFechas(@PathVariable("fechaIni") LocalDateTime fechaIni,
                                                         @PathVariable("fechaFin") LocalDateTime fechaFin){
        try {
            List<Envio> envios = envioService.listarEntreFechas(fechaIni,fechaFin);
            return ResponseEntity.ok(envios);
        }catch (Exception e){
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @GetMapping("/listarHastaFecha/{fechaFin}")
    public ResponseEntity<List<ListaEnviosDTO>> listarHastaFecha(@PathVariable("fechaFin") LocalDateTime fechaFin) {
        try {
            List<Envio> envios = envioService.listarHastaFechas(fechaFin);
            List<ListaEnviosDTO> enviosDTO = envios.stream()
                    .map(envio -> convertToDTO(envio, fechaFin))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(enviosDTO);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/listarHastaFechaV2/{fechaFin}")
    public ResponseEntity<List<ListaEnviosDTO>> listarHastaFecha(
            @PathVariable("fechaFin") LocalDateTime fechaFin,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        try {
            Page<Envio> enviosPage = envioService.listarHastaFechasV2(fechaFin, PageRequest.of(page, size));
            List<ListaEnviosDTO> enviosDTO = enviosPage.getContent().stream()
                    .map(envio -> convertToDTO(envio, fechaFin))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(enviosDTO);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/listarHastaFechaBack/{fechaFin}")
    public ResponseEntity<List<Envio>> listarHastaFechaBack(@PathVariable("fechaFin") LocalDateTime fechaFin) {
        try {
            List<Envio> envios = envioService.listarHastaFechaSinProcesar(fechaFin);
            return ResponseEntity.ok(envios);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/detalles/{id}")
    public ResponseEntity<Envio> detallesEnvioXId(@PathVariable("id") int id){
        Optional<Envio> resultado = envioService.datellaesXId(id);
        return resultado
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/listarDetalleEnvioDTO/{id}")
    public ResponseEntity<List<DetalleEnvioDTO>> listarDetalleEnvioDTO(@PathVariable("id") int id){
        try {
            List<DetalleEnvioDTO> detallesEnvioDTO = envioService.listarDetalleEnvioDTO(id);
            return ResponseEntity.ok(detallesEnvioDTO);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar el detalle", e);
        }
    }

    @GetMapping("/listarTrayectoriasXEnvios")
    public ResponseEntity<List<TrayectoriasEnviosDTO>> listarTrayectoriasXEnvios(){
        try {
            List<TrayectoriasEnviosDTO> trayectoriasEnviosDTO = envioService.listarTrayectoriasXEnvios();
            return ResponseEntity.ok(trayectoriasEnviosDTO);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la lista de trayectorias por envio", e);
        }
    }

    @GetMapping("/listarTrayectoriasXEnviosV2")
    public ResponseEntity<List<TrayectoriasEnviosDTO>> listarTrayectoriasXEnviosV2(){
        try {
            List<TrayectoriasEnviosDTO> trayectoriasEnviosDTO = envioService.listarTrayectoriasXEnviosV2();
            List<TrayectoriasEnviosDTO> adjustedTrayectoriasEnviosDTO = trayectoriasEnviosDTO.stream().map(trayectoria -> {
                return new TrayectoriasEnviosDTO() {
                    @Override
                    public Long getIdVuelo() {
                        return trayectoria.getIdVuelo();
                    }

                    @Override
                    public String getNombreOrigen() {
                        return trayectoria.getNombreOrigen();
                    }

                    @Override
                    public String getPaisOrigen() {
                        return trayectoria.getPaisOrigen();
                    }

                    @Override
                    public String getCodigoOrigen() {
                        return trayectoria.getCodigoOrigen();
                    }

                    @Override
                    public Double getLatitudOrigen() {
                        return trayectoria.getLatitudOrigen();
                    }

                    @Override
                    public Double getLongitudOrigen() {
                        return trayectoria.getLongitudOrigen();
                    }

                    @Override
                    public String getNombreDestino() {
                        return trayectoria.getNombreDestino();
                    }

                    @Override
                    public String getPaisDestino() {
                        return trayectoria.getPaisDestino();
                    }

                    @Override
                    public String getCodigoDestino() {
                        return trayectoria.getCodigoDestino();
                    }

                    @Override
                    public Double getLatitudDestino() {
                        return trayectoria.getLatitudDestino();
                    }

                    @Override
                    public Double getLongitudDestino() {
                        return trayectoria.getLongitudDestino();
                    }

                    @Override
                    public LocalDateTime getInicio() {
                        return trayectoria.getInicio().minus(5, ChronoUnit.HOURS);
                    }

                    @Override
                    public LocalDateTime getFin() {
                        return trayectoria.getFin().minus(5, ChronoUnit.HOURS);
                    }

                    @Override
                    public Long getIdAeropuertoOrigen() {
                        return trayectoria.getIdAeropuertoOrigen();
                    }

                    @Override
                    public Long getIdAeropuertoDestino() {
                        return trayectoria.getIdAeropuertoDestino();
                    }

                    @Override
                    public Integer getCapacidadTotal() {
                        return trayectoria.getCapacidadTotal();
                    }

                    @Override
                    public Integer getCapacidadTotalDisponible() {
                        return trayectoria.getCapacidadTotalDisponible();
                    }
                };
            }).collect(Collectors.toList());

            return ResponseEntity.ok(adjustedTrayectoriasEnviosDTO);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar la lista de trayectorias por envio", e);
        }
    }



    @GetMapping("/listarTrayectoriasXEnviosPag")
    public ResponseEntity<List<TrayectoriasEnviosDTO>> listarTrayectoriasXEnviosPag(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TrayectoriasEnviosDTO> trayectoriasPage = envioService.listarTrayectoriasXEnviosPag(pageable);
        return ResponseEntity.ok(trayectoriasPage.getContent());
    }

    @GetMapping("/listarTrayectoriasXEnviosPagV2")
    public ResponseEntity<Page<TrayectoriasEnviosDTO>> listarTrayectoriasXEnviosPagV2(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TrayectoriasEnviosDTO> trayectoriasPage = envioService.listarTrayectoriasXEnviosPag(pageable);
        return ResponseEntity.ok(trayectoriasPage);
    }

    @GetMapping("/ruta/{id}")
    public ResponseEntity<List<VueloRutaDTO>> listarRuta(@PathVariable("id") int idEnvio){
        try {
            Envio envio = envioService.listarXId(idEnvio).orElseGet(null);
            List<VueloRutaDTO> ruta = new ArrayList<>();
            if(envio!= null){
                Aeropuerto aeropuertoOrigen = envio.getAeropuertoOrigen();
                Aeropuerto aeropuertoDestino = envio.getAeropuertoDestino();
                for(Vuelo vuelo:envio.getVuelos()){
                    VueloRutaDTO vueloRuta = new VueloRutaDTO(vuelo.getIdVuelo(),aeropuertoOrigen.getNombre(),
                            aeropuertoOrigen.getPais(),aeropuertoOrigen.getCodigo(),aeropuertoOrigen.getLatitud(),
                            aeropuertoOrigen.getLongitud(), aeropuertoDestino.getNombre(), aeropuertoDestino.getPais(),
                            aeropuertoDestino.getCodigo(),aeropuertoDestino.getLatitud(), aeropuertoDestino.getLongitud(),
                            vuelo.getHoraSalida(), vuelo.getHoraLlegada(),
                            vuelo.getOrigen(), vuelo.getDestino(), vuelo.getCapacidadTotal(),vuelo.getCapacidadDisponible());
                    ruta.add(vueloRuta);
                }
            }
            return ResponseEntity.ok(ruta);
        }catch (Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo recuperar las rutas del envio " + idEnvio, e);

        }
    }

    /*Función que indica si algún envío del periodo fue rechazado, es decir, si la operación colapsó*/
    @GetMapping("/hayRechazados/{fechaIni}/{fechaFin}")
    public boolean hayRechazados(@PathVariable("fechaIni") LocalDateTime fechaIni,
                                 @PathVariable("fechaFin") LocalDateTime fechaFin) {
        return envioService.hayRechazados(fechaIni, fechaFin);
    }

    @GetMapping("/reporte/{fechaIni}/{fechaFin}")
    public ResponseEntity<byte[]> generarReporteEnvio(@PathVariable("fechaIni") LocalDateTime fechaIni,
                                                      @PathVariable("fechaFin") LocalDateTime fechaFin) throws MalformedURLException {
        List<Envio> envios = envioService.obtenerEnviosPlanificadosPorRangoFechas(fechaIni, fechaFin);

        if (!envios.isEmpty()) {
            byte[] pdf = ReportePDF.generarReportePDF(envios, fechaIni, fechaFin);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("filename", "reporte_simulacion.pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdf);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /*-----------------*/
    /*---Método PUT---*/
    //Faltaría replanificar
    @PutMapping("/actualizarEnvio")
    public ResponseEntity<Envio> actualizarEnvio(@RequestBody Envio envio){
        try{
            envioService.actualizarEnvio(envio);
            return ResponseEntity.ok(envio);
        }catch (Exception e){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo actualizar el envio", e);
        }
    }

    /*----------------*/
    /*---Misc. DTOs---*/
    private ListaEnviosDTO convertToDTO(Envio envio, LocalDateTime fechaFin) {
        ListaEnviosDTO dto = new ListaEnviosDTO();
        dto.setIdEnvio(envio.getIdEnvio());
        dto.setNumeroTracking(envio.getNumeroTracking());
        dto.setCodigo(envio.getCodigo());
        dto.setNumeroPaquetes(envio.getNumeroPaquetes());
        dto.setPaquetes(envio.getPaquetes());

        // Actualiza el estado de los vuelos de cada paquete
        for (Paquete paquete : dto.getPaquetes()) {
            for (Vuelo vuelo : paquete.getVuelos()) {
                vuelo.determinarEstado(fechaFin);
            }
        }

        AeropuertoNombreCodigoDTO origenDTO = new AeropuertoNombreCodigoDTO();
        origenDTO.setCodigo(envio.getAeropuertoOrigen().getCodigo());
        origenDTO.setIdAeropuerto(envio.getAeropuertoOrigen().getIdAeropuerto());
        origenDTO.setNombre(envio.getAeropuertoOrigen().getNombre());
        dto.setAeropuertoOrigen(origenDTO);

        AeropuertoNombreCodigoDTO destinoDTO = new AeropuertoNombreCodigoDTO();
        destinoDTO.setCodigo(envio.getAeropuertoDestino().getCodigo());
        destinoDTO.setIdAeropuerto(envio.getAeropuertoDestino().getIdAeropuerto());
        destinoDTO.setNombre(envio.getAeropuertoDestino().getNombre());
        dto.setAeropuertoDestino(destinoDTO);

        dto.setHoraCreacion(fechaFin);

        return dto;
    }

    private EnvioVueloEstadoDTO convertToDTOEnvioVuelo(Envio envio) {
        EnvioVueloEstadoDTO envioDTO = new EnvioVueloEstadoDTO();
        envioDTO.setIdEnvio(envio.getIdEnvio());
        envioDTO.setNumeroTracking(envio.getNumeroTracking());
        envioDTO.setCodigo(envio.getCodigo());
        envioDTO.setNumeroPaquetes(envio.getNumeroPaquetes());
        envioDTO.setAeropuertoOrigen(envio.getAeropuertoOrigen());
        envioDTO.setAeropuertoDestino(envio.getAeropuertoDestino());
        envioDTO.setHoraRealSalidaOrigen(envio.getHoraRealSalidaOrigen());
        envioDTO.setHoraRealLlegadaDestino(envio.getHoraRealLlegadaDestino());
        envioDTO.setHoraMaximaLlegada(envio.getHoraMaximaLlegada());
        envioDTO.setEstado(envio.getEstado());
        envioDTO.setInterContinental(envio.isInterContinental());
        envioDTO.setHoraCreacion(envio.getHoraCreacion());

        List<Paquete> paquetes = envio.getPaquetes();
        envioDTO.setPaquetes(paquetes);

        // Convertir la lista de vuelos a DTOs
        envioDTO.setVuelos(convertVuelosToDTOs(envio.getVuelos()));

        return envioDTO;
    }

    private List<VueloEstadoDTO> convertVuelosToDTOs(List<Vuelo> vuelos) {
        return vuelos.stream()
                .map(this::convertVueloToDTO)
                .collect(Collectors.toList());
    }

    private VueloEstadoDTO convertVueloToDTO(Vuelo vuelo) {
        VueloEstadoDTO vueloDTO = new VueloEstadoDTO();
        vueloDTO.setIdVuelo(vuelo.getIdVuelo());
        vueloDTO.setDuracion(vuelo.getDuracion());
        vueloDTO.setCapacidadTotal(vuelo.getCapacidadTotal());
        vueloDTO.setCapacidadDisponible(vuelo.getCapacidadDisponible());
        vueloDTO.setHoraSalida(vuelo.getHoraSalida());
        vueloDTO.setHoraLlegada(vuelo.getHoraLlegada());
        Optional<Aeropuerto> aeropuertoOrigen = aeropuertoService.listarXId(vuelo.getOrigen());
        Optional<Aeropuerto> aeropuertoDestino = aeropuertoService.listarXId(vuelo.getDestino());

        vueloDTO.setAeropuertoOrigen(aeropuertoOrigen.get());
        vueloDTO.setAeropuertoDestino(aeropuertoDestino.get());
        vueloDTO.setEstado(vuelo.getEstado());

        return vueloDTO;
    }
}
