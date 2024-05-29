package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dto.CapacidadAeropuertoDTO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AeropuertoServiceImpl implements AeropuertoService{


    @Autowired
    private AeropuertoRepository aeropuertoRepository;


    @Override
    public List<Aeropuerto> listarTodos() {
        return aeropuertoRepository.findByActivoTrue();
    }
    @Override
    public Aeropuerto insertar(Aeropuerto aeropuerto) {
        return aeropuertoRepository.save(aeropuerto);
    }

    @Override
    public Optional<Aeropuerto> listarXId(int idAeropuerto) {
        return aeropuertoRepository.findById(idAeropuerto);
    }

    @Override
    public List<Aeropuerto> listarEntreHoras(LocalDateTime horaMin, LocalDateTime horaMax) {
        return null;
    }

    @Override
    public List<CapacidadAeropuertoDTO> listarCapacidadXId(int idAeropuerto) {
        return aeropuertoRepository.findCapacidadesByAeropuertoId(idAeropuerto);
    }
}
