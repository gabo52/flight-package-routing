package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoDTO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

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
    public List<AeropuertoDTO> obtenerCapacidadesPorHora(LocalDateTime hora) {
        List<Object[]> aeropuertosObject  = aeropuertoRepository.listarAeropuertosConCapacidadesEntreHoras(hora,hora.plusHours(1));
        List<AeropuertoDTO> aeropuertosDTO = new ArrayList<>();
        for(Object[] resultado: aeropuertosObject){
            AeropuertoDTO aeropuertoDTO = new AeropuertoDTO();
            Integer idAeropuerto = (Integer) resultado[0];
            String ciudad = (String) resultado[1];
            Timestamp fechaTs = ((Timestamp) resultado[2]);
            LocalDateTime fecha;
            if(fechaTs==null){
                fecha = hora;
            }else{
                fecha = fechaTs.toLocalDateTime();
            }



            Integer capacidadTotal= (Integer) resultado[3];
            Integer usada= (Integer) resultado[4];

            if(usada == null){
                usada = 0;
            }
            aeropuertoDTO.setIdAeropuerto(idAeropuerto);
            aeropuertoDTO.setCiudad(ciudad);
            aeropuertoDTO.setCapacidadTotal(capacidadTotal);
            aeropuertoDTO.setCapacidadUsada(usada);
            aeropuertosDTO.add(aeropuertoDTO);
        }
        return aeropuertosDTO;
    }

    @Override
    public String borrarXId(int idAeropuerto) {
        aeropuertoRepository.setActivoFalse(idAeropuerto);
        return "El aeropuerto con id " + idAeropuerto + " ha sido desactivado.";
    }

    @Override
    public void eliminarTodos() {
        aeropuertoRepository.deleteAll();
    }

    /*Funciones a eliminar*/
/* @Override
    public List<Aeropuerto> listarEntreHoras(LocalDateTime horaMin, LocalDateTime horaMax) {
        return null;
    }*/

/* @Override
    public List<AeropuertoCapacidadDTO> listarCapacidadXId(int idAeropuerto) {
        return aeropuertoRepository.findCapacidadesByAeropuertoId(idAeropuerto);
} */

}
