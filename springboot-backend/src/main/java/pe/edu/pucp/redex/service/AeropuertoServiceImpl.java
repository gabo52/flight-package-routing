package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoDTO;
import pe.edu.pucp.redex.dto.Aeropuerto.AeropuertoDTOV2;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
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
        List<Object[]> aeropuertosObject  = aeropuertoRepository.listarAeropuertosConCapacidades(hora.truncatedTo(ChronoUnit.HOURS));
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

    @Override
    public List<AeropuertoDTOV2> obtenerCapacidadesPorHoraV2(LocalDateTime hora) {
        List<Object[]> aeropuertosObject  = aeropuertoRepository.listarAeropuertosConCapacidadesV2(hora.truncatedTo(ChronoUnit.HOURS));
        List<AeropuertoDTOV2> aeropuertosDTOV2 = new ArrayList<>();
        for(Object[] resultado: aeropuertosObject){
            AeropuertoDTOV2 aeropuertoDTOV2 = new AeropuertoDTOV2();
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
            String pais = (String) resultado[5];
            float latitud = (float) resultado[6];
            float longitud = (float) resultado[7];

            if(usada == null){
                usada = 0;
            }
            aeropuertoDTOV2.setIdAeropuerto(idAeropuerto);
            aeropuertoDTOV2.setCiudad(ciudad);
            aeropuertoDTOV2.setCapacidadTotal(capacidadTotal);
            aeropuertoDTOV2.setCapacidadUsada(usada);
            aeropuertoDTOV2.setPais(pais);
            aeropuertoDTOV2.setLatitud(latitud);
            aeropuertoDTOV2.setLongitud(longitud);
            aeropuertosDTOV2.add(aeropuertoDTOV2);
        }
        return aeropuertosDTOV2;
    }

    @Override
    public Page<AeropuertoDTO> obtenerCapacidadesPorHoraPag(LocalDateTime hora, Pageable pageable) {
        Page<Object[]> aeropuertosPage = aeropuertoRepository.listarAeropuertosConCapacidadesPag(hora.truncatedTo(ChronoUnit.HOURS), pageable);
        return aeropuertosPage.map(resultado -> {
            AeropuertoDTO aeropuertoDTO = new AeropuertoDTO();
            Integer idAeropuerto = (Integer) resultado[0];
            String ciudad = (String) resultado[1];
            Timestamp fechaTs = (Timestamp) resultado[2];
            LocalDateTime fecha = fechaTs != null ? fechaTs.toLocalDateTime() : hora;
            Integer capacidadTotal = (Integer) resultado[3];
            Integer usada = resultado[4] != null ? (Integer) resultado[4] : 0;

            aeropuertoDTO.setIdAeropuerto(idAeropuerto);
            aeropuertoDTO.setCiudad(ciudad);
            aeropuertoDTO.setCapacidadTotal(capacidadTotal);
            aeropuertoDTO.setCapacidadUsada(usada);

            return aeropuertoDTO;
        });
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
