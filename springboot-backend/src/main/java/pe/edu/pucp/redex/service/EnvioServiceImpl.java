package pe.edu.pucp.redex.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.algorithm.aco.ACO;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.dto.DetalleEnvioDTO;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.repository.EnvioRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.time.ZoneOffset;

@Service
public class EnvioServiceImpl implements EnvioService{

    @Autowired
    private EnvioRepository envioRepository;
    @Autowired
    private VueloService vueloService;
    @Autowired
    private AeropuertoService aeropuertoService;



    @Override
    public Envio procesarEnvio(Envio envio) {
        // Ver como jalar toda la data a sistema Vuelos
        SistemaVuelos sistemaVuelos = new SistemaVuelos();
        LocalDateTime horaSalida = envio.getHoraRealSalidaOrigen();
        sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertoService.listarTodos());
        LocalDateTime horaMaxLlegada = envio.calcularMaxHoraLlegada(sistemaVuelos);
        sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaSalida,horaMaxLlegada));

        envio = ACO.procesarEnvio(envio,sistemaVuelos);

        int lastId = envioRepository.findLastEnvioId().orElse(0);
        Hashids hashids = new Hashids("un_salt_", 8);
        String code = hashids.encode(lastId);
        envio.setNumeroTracking(code);
        if(Objects.equals(envio.getCodigo(), "") || envio.getCodigo() == null){
            envio.setCodigo(String.valueOf(lastId+1));
        }
        return envioRepository.save(envio);
    }

    @Override
    public List<Envio> procesarEnviosSimulacion(List<Envio> envios) {
        int lastId = envioRepository.findLastEnvioId().orElse(0);

        Hashids hashids = new Hashids("un_salt_", 8);
        for(Envio envioNoProcesado: envios){
            String code = hashids.encode(lastId);
            envioNoProcesado.setNumeroTracking(code);
            if(Objects.equals(envioNoProcesado.getCodigo(), "") || envioNoProcesado.getCodigo() == null){
                envioNoProcesado.setCodigo(String.valueOf(lastId+1));
            }
            lastId++;
        }
        return envioRepository.saveAll(envios);
    }
    @Override
    public List<Envio> listarEnviosTodos() {
        return envioRepository.findAll();
    }

    @Override
    public Optional<Envio> listarXId(int id) {
        return envioRepository.findById(id);
    }

    @Override
    public Optional<Envio> datellaesXId(int id) { return envioRepository.getDetallesXId(id); }

    @Override
    public void actualizarEnvio(Envio envio) throws Exception {
        Optional<Envio> envioExistente = envioRepository.findById(envio.getIdEnvio());
        if (envioExistente.isPresent()) {
            envioRepository.save(envio);
        } else {
            throw new Exception("El envío no existe");
        }
    }

    @Override
    public List<DetalleEnvioDTO> listarDetalleEnvioDTO(int id) {
        return envioRepository.listarDetalleEnvioDTOxID(id);
    }

    @Override
    public List<Envio> procesarEnviosSimulacion1Dia(List<Envio> envios) {
        SistemaVuelos sistemaVuelos = new SistemaVuelos();
        LocalDateTime horaReferencia = envios.get(0).getHoraRealSalidaOrigen();
        LocalDateTime inicioDelDia = horaReferencia.withHour(0).withMinute(0).withSecond(0);
        LocalDateTime finDelDia = horaReferencia.withHour(23).withMinute(59).withSecond(59);

        sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas(inicioDelDia,finDelDia));
        sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertoService.listarTodos());

        for(int i=0; i<envios.size();i++){
            Envio _envio =ACO.procesarEnvio(envios.get(i),sistemaVuelos);
            if(_envio.getEstado()=="Rechazado"){
                break;
            }
        }
        return envioRepository.saveAll(envios);
    }

    @Override
    public List<Envio> traerxHora(LocalDateTime horaProcesamiento) {
        // Calcular el tiempo de fin de la hora sumando una hora al tiempo de inicio y restando un segundo
        LocalDateTime finDeLaHora = horaProcesamiento.plusHours(1).minusSeconds(1);
        return envioRepository.traerxHora(horaProcesamiento, finDeLaHora);
    }

    @Override
    public List<Envio> listarEntreFechas(LocalDateTime fechaIni, LocalDateTime fechaFin) {
        return envioRepository.findByHoraRealSalidaOrigenBetween(fechaIni,fechaFin);
    }

    @Override
    public List<Envio> listarHastaFechas(LocalDateTime fechaFin) {
        return envioRepository.findByHoraRealSalidaOrigenBefore(fechaFin);
    }

}
