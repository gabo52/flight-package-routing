package pe.edu.pucp.redex.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dto.Envios.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.Envios.PaginaEnviosDTO;
import pe.edu.pucp.redex.dto.Envios.TrayectoriasEnviosDTO;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.model.MotivoRechazo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public interface EnvioService {

    public Envio procesarEnvio(Envio envio);

    public List<Envio> listarEnviosTodos();

    public PaginaEnviosDTO listarFilas(Pageable pageable);

    public Optional<Envio> listarXId(int id);

    public List<Envio> obtenerEnviosPlanificadosPorRangoFechas(LocalDateTime fechaIni, LocalDateTime fechaFin);

    public Optional<Envio> datellaesXId(int id);

    public void actualizarEnvio(Envio envio) throws Exception;
    
    public List<DetalleEnvioDTO> listarDetalleEnvioDTO(int id);

    public List<Envio> procesarEnviosSimulacion(List<Envio> envios);
    public List<Envio> traerxHora(LocalDateTime horaProcesamiento);

    public List<Envio> listarEntreFechas(LocalDateTime fechaIni, LocalDateTime fechaFin);

    public List<Envio> insertarEnviosProcesados(List<Envio> envios);

    public List<Envio> listarHastaFechas(LocalDateTime fechaFin);

    public List<Envio> listarHastaFechaSinProcesar(LocalDateTime fechaFin);

    public List<Envio> listarDesdeHastaFechaSinProcesar(LocalDateTime FechaIni, LocalDateTime fechaFin);

    List<TrayectoriasEnviosDTO> listarTrayectoriasXEnvios();
    List<TrayectoriasEnviosDTO> listarTrayectoriasXEnviosV2();
    public Page<TrayectoriasEnviosDTO> listarTrayectoriasXEnviosPag(Pageable pageable);

    public List<Envio> procesarEnvios(List<Envio> envios);

    public void eliminarTodos();

    public Optional<Envio> buscarSiguientePendiente();

    /** Motivo de los rechazos del periodo, o vacío si no hubo. Si hay de los dos tipos, manda la falta de espacio. */
    public Optional<MotivoRechazo> buscarMotivoRechazo(LocalDateTime fechaIni, LocalDateTime fechaFin);

    public Page<Envio> listarHastaFechasV2(LocalDateTime fechaFin, Pageable pageable);
}
