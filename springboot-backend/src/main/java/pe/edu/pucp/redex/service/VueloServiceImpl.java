package pe.edu.pucp.redex.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.algorithm.aco.Vuelo;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.repository.VueloRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VueloServiceImpl implements VueloService{

    @Autowired
    private VueloRepository vueloRepository;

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
    public List<Vuelo> listarVuelosEntreFechas2(LocalDateTime horaGMTSalida, LocalDateTime horaGMTLlegada) {
        return vueloRepository.findByHoraSalidaAfterAndHoraLlegadaBefore(horaGMTSalida,horaGMTLlegada);
    }
}
