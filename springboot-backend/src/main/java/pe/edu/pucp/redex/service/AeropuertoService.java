package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dao.AeropuertoDAO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public interface AeropuertoService {
    public List<Aeropuerto> listarAeropuertosTodos();
}
