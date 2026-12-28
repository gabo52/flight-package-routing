package pe.edu.pucp.redex.service;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pucp.redex.dto.Envios.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.Envios.TrayectoriasEnviosDTO;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.PaqueteRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service

public class EnvioServiceImpl implements EnvioService{


    @Autowired
    private EnvioRepository envioRepository;

    @Autowired
    private PaqueteRepository paqueteRepository;

    @Override
    public Envio procesarEnvio(Envio envio) {
        // Persistir el envio y los paquetes asociados en una transacción
        Envio savedEnvio = envioRepository.save(envio);

        for (Paquete paquete : envio.getPaquetes()) {
            paquete.setEnvio(savedEnvio);  // Asegurarse de que cada paquete tiene la referencia al envio
            paqueteRepository.save(paquete);
        }
        return savedEnvio;
    }

    @Override
    public List<Envio> procesarEnvios(List<Envio> envios) {


        for(Envio envio: envios){
            if(envio.getPaquetes() != null){
                paqueteRepository.saveAll(envio.getPaquetes());
            }
        }

        envioRepository.saveAll(envios);

        return envios;
    }

    // Borra los envíos con sus paquetes y rutas, sin cargarlos en memoria
    @Override
    @Transactional
    public void eliminarTodos() {
        paqueteRepository.eliminarRutas();
        envioRepository.eliminarRutas();
        paqueteRepository.deleteAllInBatch();
        envioRepository.deleteAllInBatch();
    }

    @Override
    public boolean hayRechazados(LocalDateTime fechaIni, LocalDateTime fechaFin) {
        return envioRepository.existsByEstadoAndActivoTrueAndHoraRealSalidaOrigenBetween("Rechazado", fechaIni, fechaFin);
    }

    @Override
    public Page<Envio> listarHastaFechasV2(LocalDateTime fechaFin, Pageable pageable) {
        return envioRepository.findByHoraRealSalidaOrigenBeforeV2(fechaFin, pageable);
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
    public List<Envio> obtenerEnviosPlanificadosPorRangoFechas(LocalDateTime fechaIni, LocalDateTime fechaFin) {
        return envioRepository.findByEstadoAndHoraRealSalidaOrigenBetween("Planificado", fechaIni, fechaFin);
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
    public List<Envio> insertarEnviosProcesados(List<Envio> envios) {
        return envioRepository.saveAll(envios);
    }

    @Override
    public int obtenerUltimoId() {
        return envioRepository.findLastEnvioId().orElse(0);
    }
    public List<Envio> listarHastaFechas(LocalDateTime fechaFin) {
        return envioRepository.findByHoraRealSalidaOrigenBefore(fechaFin);
    }

    @Override
    public List<Envio> listarHastaFechaSinProcesar(LocalDateTime fechaFin) {
        return envioRepository.findByHoraRealSalidaOrigenBeforeAndEstadoEquals(fechaFin);
    }

    @Override
    public List<Envio> listarDesdeHastaFechaSinProcesar(LocalDateTime FechaIni, LocalDateTime fechaFin) {
        return envioRepository.findByHoraRealSalidaOrigenBeforeAndEstadoEqualsV2(FechaIni, fechaFin);
    }

    @Override
    public List<TrayectoriasEnviosDTO> listarTrayectoriasXEnvios() {
        return envioRepository.listarTrayectoriasXEnvios();
    }

    @Override
    public List<TrayectoriasEnviosDTO> listarTrayectoriasXEnviosV2() {
        return envioRepository.listarTrayectoriasXEnvios();
    }

    @Override
    public Page<TrayectoriasEnviosDTO> listarTrayectoriasXEnviosPag(Pageable pageable) {
        return envioRepository.listarTrayectoriasXEnviosPag(pageable);
    }

}
