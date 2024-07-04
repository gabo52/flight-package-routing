package pe.edu.pucp.redex.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoDTO;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoDTOV2;
import pe.edu.pucp.redex.model.Aeropuerto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public interface AeropuertoService {
    public List<Aeropuerto> listarTodos();
    public Aeropuerto insertar(Aeropuerto aeropuerto);
    public Optional<Aeropuerto> listarXId(int idAeropuerto);
    public List<AeropuertoDTO> obtenerCapacidadesPorHora(LocalDateTime hora);
    public Page<AeropuertoDTO> obtenerCapacidadesPorHoraPag(LocalDateTime hora, Pageable pageable);

    public String borrarXId(int idAeropuerto);

    public void eliminarTodos();

    List<AeropuertoDTOV2> obtenerCapacidadesPorHoraV2(LocalDateTime hora);
    /*Funciones a eliminar*/
    //public List<Aeropuerto> listarEntreHoras(LocalDateTime horaMin, LocalDateTime horaMax);
    //public List<AeropuertoCapacidadDTO> listarCapacidadXId(int idAeropuerto);
}
