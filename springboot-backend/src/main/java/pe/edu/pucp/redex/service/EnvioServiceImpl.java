package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.algorithm.aco.ACO;
import pe.edu.pucp.redex.algorithm.aco.SistemaVuelos;
import pe.edu.pucp.redex.model.Envio;
import pe.edu.pucp.redex.repository.EnvioRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EnvioServiceImpl implements EnvioService{


    @Autowired
    private EnvioRepository envioRepository;
    @Autowired
    private VueloService vueloService;
    @Autowired
    private AeropuertoService aeropuertoService;

    @Override
    public Envio procesarEnvio(Envio envio) {
        // Ver como jalar toda la data a sistema Vuelos
        SistemaVuelos sistemaVuelos = new SistemaVuelos();
        LocalDateTime horaSalida = envio.getHoraRealSalidaOrigen();
        LocalDateTime horaMaxLlegada = envio.getHoraEstimadaLlegada();
        sistemaVuelos.cargarVuelosDesdeBD(vueloService.listarVuelosEntreFechas(horaSalida,horaMaxLlegada));
        sistemaVuelos.cargarAeropuertosDesdeBD(aeropuertoService.listarAeropuertosTodos());
        envio =ACO.procesarEnvio(envio,sistemaVuelos);
        if(envio.getEstado()!="Rechazado"){
            //vueloService.cargarVuelos(envio.getVuelos());
            //aeropuertoService.cargarAeropuertos(envio.getVuelos());
        }
        return envioRepository.save(envio);
    }

    @Override
    public List<Envio> listarEnviosTodos() {
        return envioRepository.findAll();
    }

    @Override
    public Optional<Envio> listarXId(int id) {
        return envioRepository.findById(id);
    }
}
