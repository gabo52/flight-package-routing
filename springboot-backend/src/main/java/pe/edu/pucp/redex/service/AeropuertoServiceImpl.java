package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dto.AeropuertoCapacidadDTO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
    public List<AeropuertoCapacidadDTO> listarCapacidadXId(int idAeropuerto) {
        return aeropuertoRepository.findCapacidadesByAeropuertoId(idAeropuerto);
    }

    @Override
    public List<Aeropuerto> obtenerCapacidadesEntreFechas(LocalDateTime desde, LocalDateTime hasta) {
        List<Object[]> resultados  = aeropuertoRepository.listarAeropuertosConCapacidadesEntreFechas(desde,hasta);
        Map<Integer, Aeropuerto> aeropuertoMap = new HashMap<>();

        for (Object[] resultado : resultados) {
            Integer idAeropuerto = (Integer) resultado[0];
            String nombre = (String) resultado[1];
            LocalDateTime fecha = ((Timestamp) resultado[2]).toLocalDateTime();
            Integer capacidadUsada = (Integer) resultado[3];

            Aeropuerto aeropuerto = aeropuertoMap.get(idAeropuerto);
            if (aeropuerto == null) {
                aeropuerto = new Aeropuerto();
                aeropuerto.setIdAeropuerto(idAeropuerto);
                aeropuerto.setNombre(nombre);
                aeropuerto.setAlmacenamientoPorIntervalo(new HashMap<>());
                aeropuertoMap.put(idAeropuerto, aeropuerto);
            }

            aeropuerto.getAlmacenamientoPorIntervalo().put(fecha, capacidadUsada);
        }
        return aeropuertoMap.values().stream().collect(Collectors.toList());
    }
}
