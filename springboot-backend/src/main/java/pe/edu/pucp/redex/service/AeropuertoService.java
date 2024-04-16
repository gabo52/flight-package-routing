package pe.edu.pucp.redex.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import pe.edu.pucp.redex.dao.AeropuertoDAO;
import pe.edu.pucp.redex.model.Aeropuerto;
import pe.edu.pucp.redex.model.Envio;

import java.util.ArrayList;
import java.util.Optional;

@Service
public class AeropuertoService {
    private final AeropuertoDAO aeropuertoDAO;

    @Autowired
    public AeropuertoService(@Qualifier("aeropuertoDAO") AeropuertoDAO aeropuertoDAO) {
        this.aeropuertoDAO = aeropuertoDAO;
    }

    public int insertarAeropuertos(ArrayList<Aeropuerto> aeropuertos){
        for(Aeropuerto _aeropuerto: aeropuertos){
            aeropuertoDAO.insertarAeropuerto(_aeropuerto);
        }
        return 1;
    }

    public ArrayList<Aeropuerto> listarAeropuertosTodos(){
        return aeropuertoDAO.listarAeropuertosTodos();
    }

    public Optional<Aeropuerto> listarAeropuertoPorCodigoCiudad(String codigoCiudad){
        return aeropuertoDAO.listarPorCodigoCiudad(codigoCiudad);
    }
}
