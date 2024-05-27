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
import java.util.Optional;

@Service
public class EnvioServiceImpl implements EnvioService{

    @Autowired
    private EnvioRepository envioRepository;
    @Autowired
    private VueloService vueloService;
    @Autowired
    private AeropuertoService aeropuertoService;
    @PersistenceContext
    private EntityManager entityManager;


    @Override
    public Envio procesarEnvio(Envio envio) {
        // Ver como jalar toda la data a sistema Vuelos
        SistemaVuelos sistemaVuelos = new SistemaVuelos();
        LocalDateTime horaSalida = envio.getHoraRealSalidaOrigen();
        LocalDateTime horaMaxLlegada = envio.getHoraEstimadaLlegada();
        sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas2(horaSalida,horaMaxLlegada));
        sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertoService.listarTodos());
        envio =ACO.procesarEnvio(envio,sistemaVuelos);

        int lastId = envioRepository.findLastEnvioId();
        Hashids hashids = new Hashids("un_salt_", 8);
        String trackingCode = hashids.encode(lastId);
        envio.setCodigo(trackingCode);
        return envioRepository.save(envio);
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

}
