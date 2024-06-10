package pe.edu.pucp.redex.service;

import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dto.AeropuertoCapacidadDTO;
import pe.edu.pucp.redex.dto.AeropuertoDTO;
import pe.edu.pucp.redex.model.Aeropuerto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public interface AeropuertoService {
    public List<Aeropuerto> listarTodos();
    public Aeropuerto insertar(Aeropuerto aeropuerto);
    public Optional<Aeropuerto> listarXId(int idAeropuerto);
    public List<AeropuertoDTO> obtenerCapacidadesPorHora(LocalDateTime hora);
/*Funciones a eliminar*/
    //public List<Aeropuerto> listarEntreHoras(LocalDateTime horaMin, LocalDateTime horaMax);
    //public List<AeropuertoCapacidadDTO> listarCapacidadXId(int idAeropuerto);
}
