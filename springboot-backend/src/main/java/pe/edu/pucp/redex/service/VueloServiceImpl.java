package pe.edu.pucp.redex.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.dto.DetalleEnvioDTO;
import pe.edu.pucp.redex.dto.VueloDTO;
import pe.edu.pucp.redex.repository.AeropuertoRepository;
import pe.edu.pucp.redex.repository.VueloRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VueloServiceImpl implements VueloService{


    @Autowired
    private VueloRepository vueloRepository;
    @Autowired
    private AeropuertoRepository aeropuertoRepository;

    @Override
    public Vuelo insertar(Vuelo vuelo) {
        return vueloRepository.save(vuelo);
    }

    @Override
    public List<Vuelo> listarVuelosEntreFechas(LocalDateTime horaGMTSalida, LocalDateTime horaGMTLlegada) {
        return vueloRepository.findByHoraSalidaGreaterThanEqualAndHoraLlegadaLessThanEqual(horaGMTSalida,horaGMTLlegada);
    }

    @Override
    public List<Vuelo> listarVuelosTodos() {
        return vueloRepository.findAll();
    }

    @Override
    public Optional<Vuelo> listarXId(int id) {
        return vueloRepository.findByIdVueloAndActivoTrue(id);
    }

    @Override
    public List<VueloDTO> listarVuelosDTO() {
        return vueloRepository.findVuelosDTO();
    }

    @Override
    public List<Vuelo> listarVuelosEntreFechas2(LocalDateTime horaGMTSalida, LocalDateTime horaGMTLlegada) {
        return vueloRepository.findByHoraSalidaAfterAndHoraLlegadaBefore(horaGMTSalida,horaGMTLlegada);
    }

    @Override
    public void eliminarTodosBD() {
        vueloRepository.deleteAll();
    }
}
