package pe.edu.pucp.redex.service;

import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.model.Paquete;

import java.util.List;

@Service
public interface PaqueteService {
    public List<Paquete> listarPlanificados();

    public Paquete listarXId(int idPaquete);
}
