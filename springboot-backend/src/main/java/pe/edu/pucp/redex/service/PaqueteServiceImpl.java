package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.model.Paquete;
import pe.edu.pucp.redex.repository.PaqueteRepository;

import java.util.List;

@Service
public class PaqueteServiceImpl implements PaqueteService{


    @Autowired
    PaqueteRepository paqueteRepository;
    @Override
    public List<Paquete> listarPlanificados() {
        return paqueteRepository.listarPlanificados();
    }

    @Override
    public Paquete listarXId(int idPaquete) {
        return paqueteRepository.findById(idPaquete).orElse(null);
    }
}
