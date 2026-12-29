package pe.edu.pucp.redex.service;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.pucp.redex.dto.Envios.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.Envios.PaginaEnviosDTO;
import pe.edu.pucp.redex.dto.Envios.TrayectoriasEnviosDTO;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.MotivoRechazo;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.repository.EnvioRepository;
import pe.edu.pucp.redex.repository.PaqueteRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service

public class EnvioServiceImpl implements EnvioService{


    private static final Hashids HASHIDS = new Hashids("un_salt_", 8);

    @Autowired
    private EnvioRepository envioRepository;

    @Autowired
    private PaqueteRepository paqueteRepository;

    // El rastreo sale del id, que es único: así no se repite ni cambia al planificar
    private static void asignarIdentificadores(Envio envio) {
        envio.setNumeroTracking(HASHIDS.encode(envio.getIdEnvio()));
        if (envio.getCodigo() == null || envio.getCodigo().isEmpty()) {
            envio.setCodigo(String.valueOf(envio.getIdEnvio()));
        }
        if (envio.getPaquetes() != null) {
            envio.getPaquetes().forEach(paquete -> paquete.setNumeroTracking(envio.getNumeroTracking()));
        }
    }

    @Override
    @Transactional
    public Envio procesarEnvio(Envio envio) {
        // Persistir el envio y los paquetes asociados en una transacción
        Envio savedEnvio = envioRepository.save(envio);
        asignarIdentificadores(savedEnvio);

        for (Paquete paquete : envio.getPaquetes()) {
            paquete.setEnvio(savedEnvio);  // Asegurarse de que cada paquete tiene la referencia al envio
            paqueteRepository.save(paquete);
        }
        return savedEnvio;
    }

    @Override
    @Transactional
    public List<Envio> procesarEnvios(List<Envio> envios) {
        // Al guardar un envío que ya existía, JPA cambia sus paquetes nuevos por otros vacíos: se apartan antes
        List<List<Paquete>> paquetesPorEnvio = new ArrayList<>();
        for (Envio envio : envios) {
            paquetesPorEnvio.add(envio.getPaquetes());
            envio.setPaquetes(null);
        }
        List<Envio> guardados = envioRepository.saveAll(envios);

        for (int i = 0; i < guardados.size(); i++) {
            Envio guardado = guardados.get(i);
            guardado.setPaquetes(paquetesPorEnvio.get(i));
            envios.get(i).setPaquetes(paquetesPorEnvio.get(i));
            asignarIdentificadores(guardado);
            if (guardado.getPaquetes() != null) {
                guardado.getPaquetes().forEach(paquete -> paquete.setEnvio(guardado));
                paqueteRepository.saveAll(guardado.getPaquetes());
            }
        }

        return guardados;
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
    public Optional<Envio> buscarSiguientePendiente() {
        return envioRepository.findFirstByEstadoAndActivoTrueOrderByHoraRealSalidaOrigen("Pendiente");
    }

    @Override
    public Optional<MotivoRechazo> buscarMotivoRechazo(LocalDateTime fechaIni, LocalDateTime fechaFin) {
        List<MotivoRechazo> motivos = envioRepository.buscarMotivosRechazo(fechaIni, fechaFin);
        if (motivos.isEmpty()) {
            return Optional.empty();
        }
        // Los rechazos anteriores a que se guardara el motivo lo tienen en null: contaban como falta de espacio
        boolean soloFaltanVuelos = motivos.equals(List.of(MotivoRechazo.SIN_VUELOS));
        return Optional.of(soloFaltanVuelos ? MotivoRechazo.SIN_VUELOS : MotivoRechazo.SIN_ESPACIO);
    }

    @Override
    public Page<Envio> listarHastaFechasV2(LocalDateTime fechaFin, Pageable pageable) {
        return envioRepository.findByHoraRealSalidaOrigenBeforeV2(fechaFin, pageable);
    }


    @Override
    @Transactional
    public List<Envio> procesarEnviosSimulacion(List<Envio> envios) {
        List<Envio> guardados = envioRepository.saveAll(envios);
        guardados.forEach(EnvioServiceImpl::asignarIdentificadores);
        return guardados;
    }
    @Override
    public List<Envio> listarEnviosTodos() {
        return envioRepository.findAll();
    }

    @Override
    public PaginaEnviosDTO listarFilas(Pageable pageable) {
        Page<PaginaEnviosDTO.Fila> pagina = envioRepository.listarFilas(pageable);
        return new PaginaEnviosDTO(pagina.getTotalElements(), pagina.getContent());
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
        return envioRepository.listarTrayectoriasXEnvios(null, null);
    }

    @Override
    public List<TrayectoriasEnviosDTO> listarTrayectoriasXEnviosV2(LocalDateTime desde, LocalDateTime hasta) {
        return envioRepository.listarTrayectoriasXEnvios(desde, hasta);
    }

    @Override
    public long contarEntregados(LocalDateTime desde, LocalDateTime hasta) {
        return envioRepository.contarEntregados(desde, hasta);
    }

    @Override
    public Page<TrayectoriasEnviosDTO> listarTrayectoriasXEnviosPag(Pageable pageable) {
        return envioRepository.listarTrayectoriasXEnviosPag(pageable);
    }

}
