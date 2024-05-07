package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.repository.AeropuertoRepository;

import java.util.List;

@Service
public class AeropuertoServiceImpl implements AeropuertoService{

    @Autowired
    private AeropuertoRepository aeropuertoRepository;


    @Override
    public List<Aeropuerto> listarAeropuertosTodos() {
        return aeropuertoRepository.findAll();
    }
}
